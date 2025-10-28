module com.example.calculators {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jbcrypt;


    opens com.example.calculators to javafx.fxml;
    exports com.example.calculators;
    exports com.example.calculators.dao;
    opens com.example.calculators.dao to javafx.fxml;
    exports com.example.calculators.db;
    opens com.example.calculators.db to javafx.fxml;
}