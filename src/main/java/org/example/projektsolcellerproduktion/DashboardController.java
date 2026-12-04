package org.example.projektsolcellerproduktion;

import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

public class DashboardController {

    @FXML
    private ComboBox<String> siteComboBox;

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

    @FXML
    public void initialize() {

        loadSites();
        loadEnergyData();

        // Default date: January 1st, 2017
        datePicker.setValue(LocalDate.of(2017, 1, 1));

        siteComboBox.setOnAction(event -> updateProduction());

    }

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

}