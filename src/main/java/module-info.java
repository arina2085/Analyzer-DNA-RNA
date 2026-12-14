module com.example.analizator {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.prefs;
    requires java.sql;
    requires org.slf4j;
    requires org.xerial.sqlitejdbc;

    exports com.example.analizator;
    exports com.example.analizator.model;
    exports com.example.analizator.navigation;
    exports com.example.analizator.database;
    opens com.example.analizator.controller to javafx.fxml;
}