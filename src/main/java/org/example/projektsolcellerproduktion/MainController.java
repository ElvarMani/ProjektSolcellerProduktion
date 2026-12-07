
package org.example.projektsolcellerproduktion;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class MainController {

    @FXML
    private StackPane contentArea;

    @FXML
    public void initialize() {
        showDashboard();
    }

    @FXML
    private void showDashboard() {
        loadPage("dashboard.fxml");
    }

    private void loadPage(String page) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(page)
            );

            contentArea.getChildren().clear();

            contentArea.getChildren().add(
                    loader.load()
            );

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}