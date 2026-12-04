package org.example.projektsolcellerproduktion;

import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class HelloController {

    // TODO - link det her sammen med en ComboBox / LineChart, fra SceneBuilder
    @FXML
    private ComboBox<Data3> siteComboBox;

    @FXML
    private DatePicker datePicker;

    @FXML
    private LineChart<String, Number> productionChart;

    private StoreProductionData dataStore = new StoreProductionData();

    private CSVReader csvReader = new CSVReader();

    private ArrayList<Data3> siteList;

    @FXML
    public void initialize(){

        try {
            // Reads the energy data
            dataStore.loadData();

            // Reads the solar sites
            siteList = csvReader.readFile3();

            // Adds the sites to the ComboBox
            siteComboBox.getItems().addAll(siteList);

            // Updates the LineChart when the site ComboBox and DatePicker is used
            siteComboBox.setOnAction(event -> updateLineChart());
            datePicker.setOnAction(event -> updateLineChart());

        } catch (IOException e){
            throw new RuntimeException(e);
        }
    }

    /**
     * This method updates the LineChart with production data for the selected site and date.
     * The LineChart will only update if both a site and a date has been selected.
     */
    private void updateLineChart(){

        // Checks if they have been selected, and only goes through with this method if both are not null
        Data3 selectedSite = siteComboBox.getValue();
        LocalDate selectedDate = datePicker.getValue();

        if(selectedSite == null || selectedDate == null){
            return;
        }

        ArrayList<EnergyData> selectedData = dataStore.getData(selectedSite.getSid(), selectedDate);

        productionChart.getData().clear();

        // Creates a new data series for the selected site
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName(selectedSite.getLocation());

        // Sets the time format to hours and minutes
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        // adds the production measurements to the data series
        for (EnergyData data : selectedData){

            series.getData().add(new XYChart.Data<>(
                    data.getTime().format(formatter),
                    data.getOnline()));
        }

        productionChart.getData().add(series);

    }

}
