module com.timemanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;

    exports com.example.timemanager.ui;
    opens com.example.timemanager.ui to javafx.fxml;
    opens com.example.timemanager.model to javafx.base;
}