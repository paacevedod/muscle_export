module cl.duoc.muscleexport {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.muscleexport to javafx.fxml;
    exports cl.duoc.muscleexport;

    opens cl.duoc.muscleexport.controller to javafx.fxml;
    exports cl.duoc.muscleexport.controller;

    opens cl.duoc.muscleexport.model to javafx.fxml, javafx.base;
    exports cl.duoc.muscleexport.model;
}
