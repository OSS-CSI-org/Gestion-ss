module com.securitesociale {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;
    requires com.zaxxer.hikari;
    requires bcrypt;
    requires org.slf4j;

    // iText 7 — modules optionnels selon version
    requires kernel;
    requires layout;
    requires io;

    opens com.securitesociale to javafx.fxml;
    opens com.securitesociale.controller to javafx.fxml;
    opens com.securitesociale.model to javafx.base;
    opens com.securitesociale.config to javafx.fxml;
    opens com.securitesociale.util to javafx.fxml;

    exports com.securitesociale;
    exports com.securitesociale.controller;
    exports com.securitesociale.model;
    exports com.securitesociale.service;
    exports com.securitesociale.dao;
    exports com.securitesociale.util;
}
