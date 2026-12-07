package org.example.projektsolcellerproduktion;

import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class DashboardController {

    @FXML
    private ComboBox<Data3> siteComboBox;

    @FXML
    private Label dailyProductionLabel;

    @FXML
    private LineChart<String, Number> productionChart;

    @FXML
    private DatePicker datePicker;

    private final CSVReader csvReader = new CSVReader();

    private final StoreProductionData dataStore =
            new StoreProductionData();

    private ArrayList<Data3> siteList;

    @FXML
    public void initialize() {

        try {

            datePicker.setValue(LocalDate.of(2017, 1, 1));

            dataStore.loadData();

            siteList = csvReader.readFile3();

            siteComboBox.getItems().setAll(siteList);

            siteComboBox.setOnAction(event -> {
                updateAvailableDates();
                updateLineChart();
            });

            datePicker.setOnAction(event -> updateLineChart());

            if (!siteList.isEmpty()) {

                siteComboBox.getSelectionModel().selectFirst();

                updateAvailableDates();

                updateLineChart();
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Could not load dashboard data", e
            );

        }
    }

    /**
     * Updates the chart and production label
     * for the selected site and date.
     */
    public void updateLineChart() {

        Data3 selectedSite = siteComboBox.getValue();

        LocalDate selectedDate = datePicker.getValue();

        if (selectedSite == null || selectedDate == null) {
            clearProductionDisplay();
            return;
        }

        ArrayList<EnergyData> selectedData =
                dataStore.getData(
                        selectedSite.getSid(),
                        selectedDate
                );

        if (selectedData == null || selectedData.isEmpty()) {
            clearProductionDisplay();
            return;
        }

        updateProductionLabels(selectedData);

        updateProductionChart(selectedSite, selectedData);
    }

    /**
     * Clears the production chart and resets the label.
     */
    public void clearProductionDisplay() {

        dailyProductionLabel.setText("No Data Available");

        productionChart.getData().clear();
    }

    /**
     * Calculates the total daily production.
     */
    public void updateProductionLabels(
            ArrayList<EnergyData> selectedData) {

        double periodTotal = 0;

        for (EnergyData data : selectedData) {

            double productionKwh = data.getOnline() / 1000.0;

            periodTotal += productionKwh;
        }

        dailyProductionLabel.setText(
                String.format("%.2f kWh", periodTotal)
        );
    }

    /**
     * Creates and displays a production data series.
     */
    public void updateProductionChart(
            Data3 selectedSite,
            ArrayList<EnergyData> selectedData) {

        productionChart.getData().clear();

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        series.setName(selectedSite.getLocation());

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("HH:mm");

        for (EnergyData data : selectedData) {

            double productionKwh = data.getOnline() / 1000.0;

            series.getData().add(
                    new XYChart.Data<>(
                            data.getTime().format(formatter),
                            productionKwh
                    )
            );
        }

        productionChart.getData().add(series);
    }

    /**
     * Updates available dates in the DatePicker.
     */
    public void updateAvailableDates() {

        Data3 selectedSite = siteComboBox.getValue();

        if (selectedSite == null) {
            return;
        }

        ArrayList<LocalDate> availableDates =
                dataStore.getAvailableDates(selectedSite.getSid());

        datePicker.setDayCellFactory(picker -> new DateCell() {

            @Override
            public void updateItem(LocalDate date, boolean isEmpty) {

                super.updateItem(date, isEmpty);

                setDisable(
                        isEmpty || !availableDates.contains(date)
                );
            }
        });

        if (!availableDates.isEmpty() &&
                !availableDates.contains(datePicker.getValue())) {

            datePicker.setValue(availableDates.get(0));

        } else if (availableDates.isEmpty()) {

            clearProductionDisplay();
        }
    }
}