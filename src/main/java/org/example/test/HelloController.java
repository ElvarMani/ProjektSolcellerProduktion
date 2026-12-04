package org.example.test;

import javafx.fxml.FXML;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.chart.BarChart;
import org.example.projektsolcellerproduktion.CSVReader;
import org.example.projektsolcellerproduktion.Data2;
import org.example.projektsolcellerproduktion.Data3;
import org.example.projektsolcellerproduktion.EnergyData;
import java.util.ArrayList;
import java.io.IOException;

public class HelloController {

    @FXML
    private ComboBox<Integer> yearBox;

    @FXML
    private ComboBox<Integer> monthBox;

    @FXML
    private ComboBox<Integer> dayBox;

    @FXML
    private ComboBox<String> siteBox;

    @FXML
    private BarChart<String, Number> barChart;

    private ArrayList<EnergyData> list1;
    private ArrayList<Data2> list2;
    private ArrayList<Data3> list3;

    @FXML
    public void showDay() {

        if (yearBox.getValue() == null ||
                monthBox.getValue() == null ||
                dayBox.getValue() == null ||
                siteBox.getValue() == null) {
            return;
        }

        int year = yearBox.getValue();
        int month = monthBox.getValue();
        int day = dayBox.getValue();
        String location = siteBox.getValue();

        barChart.getData().clear();

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        series.setName(location);

        for (Data3 site : list3) {

            if (site.getLocation().equals(location)) {

                for (EnergyData data : list1) {

                    if (data.getSid() == site.getSid()
                            && data.getTime().getYear() == year
                            && data.getTime().getMonthValue() == month
                            && data.getTime().getDayOfMonth() == day) {

                        String time = data.getTime()
                                .toLocalTime().toString();

                        series.getData().add(
                                new XYChart.Data<>(
                                        time, data.getOnline()));
                    }
                }
            }
        }

        barChart.getData().add(series);
    }

    @FXML
    public void initialize() throws IOException {

        CSVReader reader = new CSVReader();

        list1 = reader.readFile();
        list2 = reader.readFile2();
        list3 = reader.readFile3();

        for (EnergyData data : list1) {

            int year = data.getTime().getYear();

            if (!yearBox.getItems().contains(year)) {
                yearBox.getItems().add(year);
            }
        }

        for (int i = 1; i <= 12; i++) {
            monthBox.getItems().add(i);
        }

        for (int i = 1; i <= 31; i++) {
            dayBox.getItems().add(i);
        }

        for (Data3 data : list3) {
            siteBox.getItems().add(data.getLocation());
        }
    }


    @FXML
    public void showMonth() {

        if (yearBox.getValue() == null ||
                monthBox.getValue() == null) {
            return;
        }

        int year = yearBox.getValue();
        int month = monthBox.getValue();

        barChart.getData().clear();

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        series.setName("Energi pr. måned");

        for (Data3 site : list3) {

            long sum = 0;

            for (EnergyData data : list1) {

                if (data.getSid() == site.getSid()
                        && data.getTime().getYear() == year
                        && data.getTime().getMonthValue() == month) {

                    sum = sum + data.getOnline();
                }
            }

            series.getData().add(
                    new XYChart.Data<>(
                            String.valueOf(site.getSid()), sum));

            barChart.getData().add(series);
            barChart.setLegendVisible(false);
            barChart.setCategoryGap(2);
            barChart.setBarGap(1);
            barChart.getXAxis().setTickLabelRotation(90);
        }
    }
}