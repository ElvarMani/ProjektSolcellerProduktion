package org.example.projektsolcellerproduktion;

import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

public class DashboardController {

    @FXML
    private ComboBox<Data3> siteComboBox;

    @FXML
    private Label currentProductionLabel;

    @FXML
    private Label dailyProductionLabel;

    @FXML
    private LineChart<String, Number> productionChart;

    @FXML
    private DatePicker datePicker;

    @FXML
    private Button dailyButton;

    @FXML
    private Button weeklyButton;

    @FXML
    private Button monthlyButton;

    private CSVReader csvReader = new CSVReader();

    private ArrayList<Data3> sites;
    private ArrayList<EnergyData> energyData;

    private String selectedPeriod = "daily";

    private StoreProductionData dataStore = new StoreProductionData();

    private ArrayList<Data3> siteList;

    @FXML
    public void initialize() {

        try {
            // loadSites();
            loadEnergyData();

            // Default date: January 1st, 2017
            datePicker.setValue(LocalDate.of(2017, 1, 1));

            // To be removed? ---------------------------------------------
            // siteComboBox.setOnAction(event -> updateProduction());

            // Reads the energy data
            dataStore.loadData();

            // Reads the solar sites
            siteList = csvReader.readFile3();

            // Adds the sites to the ComboBox
            siteComboBox.getItems().addAll(siteList);

            siteComboBox.setOnAction(event -> {
                updateAvailableDates();
                updateLineChart();
            });
            datePicker.setOnAction(event -> updateLineChart());

        } catch(IOException e){
            throw new RuntimeException(e);
        }

    }

    /*
    private void loadSites() {

        try {

            sites = csvReader.readFile3();

            for (Data3 site : sites) {

                siteComboBox.getItems().add(
                        site.getLocation() +
                                " (" + site.getSid() + ")"
                );

            }

        } catch (IOException e) {

            e.printStackTrace();

        }

    }
    */

    private void loadEnergyData() {

        try {

            energyData = csvReader.readFile();

        } catch (IOException e) {

            e.printStackTrace();

        }

    }

    @FXML
    private void showDaily() {

        selectedPeriod = "daily";
        updateProduction();

    }

    @FXML
    private void showWeekly() {

        selectedPeriod = "weekly";
        updateProduction();

    }

    @FXML
    private void showMonthly() {

        selectedPeriod = "monthly";
        updateProduction();

    }

    @FXML
    private void updateSelectedDate() {

        updateProduction();

    }

    private void updateProduction() {

        int selectedIndex = siteComboBox.getSelectionModel()
                .getSelectedIndex();

        if (selectedIndex < 0 ||
                energyData == null ||
                datePicker.getValue() == null) {
            return;
        }

        Data3 selectedSite = sites.get(selectedIndex);

        int selectedSid = selectedSite.getSid();

        LocalDate selectedDate = datePicker.getValue();

        TreeMap<String, Double> production = new TreeMap<>();

        double periodTotal = 0;
        double latestProduction = 0;

        boolean hasData = false;

        for (EnergyData data : energyData) {

            if (data.getSid() != selectedSid) {
                continue;
            }

            LocalDate date = data.getTime().toLocalDate();

            boolean include = false;
            String key = "";

            if (selectedPeriod.equals("daily")) {

                include = date.equals(selectedDate);

                key = String.format("%02d:00",
                        data.getTime().getHour());

            }

            else if (selectedPeriod.equals("weekly")) {

                include = !date.isAfter(selectedDate)
                        && !date.isBefore(selectedDate.minusDays(6));

                key = date.toString();

            }

            else if (selectedPeriod.equals("monthly")) {

                include = date.getYear() == selectedDate.getYear()
                        && date.getMonth() == selectedDate.getMonth();

                key = date.toString();

            }

            if (include) {

                double productionKwh =
                        data.getOnline() / 1000.0;

                production.put(
                        key,
                        production.getOrDefault(key, 0.0)
                                + productionKwh
                );

                periodTotal += productionKwh;

                hasData = true;

                if (date.equals(selectedDate)) {
                    latestProduction = Math.max(
                            latestProduction,
                            productionKwh
                    );
                }

            }

        }

        if (!hasData) {

            currentProductionLabel.setText("No data available");
            dailyProductionLabel.setText("No data available");

            productionChart.getData().clear();

            return;

        }

        currentProductionLabel.setText(
                String.format("%.2f kWh", latestProduction)
        );

        dailyProductionLabel.setText(
                String.format("%.2f kWh", periodTotal)
        );

        updateChart(production);

    }

    private void updateChart(
            TreeMap<String, Double> production) {

        productionChart.getData().clear();

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        series.setName("Energy production");

        for (Map.Entry<String, Double> entry
                : production.entrySet()) {

            series.getData().add(
                    new XYChart.Data<>(
                            entry.getKey(),
                            entry.getValue()
                    )
            );

        }

        productionChart.getData().add(series);

    }

    /**
     * <p>
     * This method updates the LineChart and production labels with production data for the
     * selected site and date.
     * The LineChart will only update if both a site and a date has been selected.
     * </p>
     */
    public void updateLineChart(){

        Data3 selectedSite = siteComboBox.getValue();
        LocalDate selectedDate = datePicker.getValue();

        if(selectedSite == null || selectedDate == null){
            return;
        }

        ArrayList<EnergyData> selectedData = dataStore.getData(selectedSite.getSid(), selectedDate);

        if (selectedData.isEmpty()){
            clearProductionDisplay();
            return;
        }

        updateProductionLabels(selectedData);
        updateProductionChart(selectedSite, selectedData);
    }

    /**
     * Method used to clear the production LineChart, and reset the production labels
     */
    public void clearProductionDisplay(){

        currentProductionLabel.setText("No Data Available");
        dailyProductionLabel.setText("No Data Available");

        productionChart.getData().clear();
    }

    /**
     * Method calculates the amount of kWh for the selected day, then updates the labels
     * @param selectedData
     */
    public void updateProductionLabels(ArrayList<EnergyData> selectedData){

        double periodTotal = 0;

        // Adds the production measurements to the data series
        for (EnergyData data : selectedData){

            double productionKwh = data.getOnline() / 1000.0;

            periodTotal += productionKwh;
        }

        // Updates the label
        dailyProductionLabel.setText(String.format("%.2f kWh", periodTotal));
    }

    /**
     * Method creates and displays a production data series for the selected site
     * @param selectedSite
     * @param selectedData
     */
    public void updateProductionChart(Data3 selectedSite, ArrayList<EnergyData> selectedData){

        productionChart.getData().clear();

        // Creates a new data series for the selected site, to be used in the LineChart
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName(selectedSite.getLocation());

        // Sets the time format to hours and minutes
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        for(EnergyData data : selectedData){

            double productionKwh = data.getOnline() / 1000.0;

            series.getData().add(new XYChart.Data<>(
                    data.getTime().format(formatter),
                    productionKwh));
        }

        productionChart.getData().add(series);
    }

    /**
     * <p>
     * Method used to update the available dates the user can choose in a DatePicker.
     * </p>
     * Dates that don't appear in file1.csv are disabled (greyed out).
     */
    public void updateAvailableDates(){

        Data3 selectedSite = siteComboBox.getValue();

        if (selectedSite == null){
            return;
        }

        ArrayList<LocalDate> availableDates = dataStore.getAvailableDates(selectedSite.getSid());

        // Lambda method used to create custom day cells in the DatePicker
        datePicker.setDayCellFactory(picker -> new DateCell(){

            @Override
            public void updateItem(LocalDate date, boolean isEmpty){

                // Updates all cells in the DatePicker so the user can't select any dates
                // where there is no data available.
                // So if 2020-01-01 has no data, then it is disabled (greyed out)
                super.updateItem(date, isEmpty);
                setDisable(isEmpty || !availableDates.contains(date));
            }
        }
        );
    }

}