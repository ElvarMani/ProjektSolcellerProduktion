
module org.example.projektsolcellerproduktion {

    requires javafx.controls;
    requires javafx.fxml;

    opens org.example.projektsolcellerproduktion to javafx.fxml;

    exports org.example.projektsolcellerproduktion;
}