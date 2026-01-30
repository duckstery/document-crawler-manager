module com.crawler.manager {
    requires java.desktop;
    requires java.xml.bind;

    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;

    requires org.apache.commons.io;
    requires org.apache.commons.lang3;
    requires org.slf4j;

    requires com.google.gson;
    requires com.google.api.client;
    requires com.google.api.services.drive;
    requires com.google.api.client.json.gson;
    requires com.google.auth.oauth2;
    requires com.google.auth;

    opens com.crawler.manager to javafx.fxml;
    exports com.crawler.manager;
    exports com.crawler.manager.controllers;
    opens com.crawler.manager.controllers to javafx.fxml;
    exports com.crawler.manager.controllers.common;
    exports com.crawler.manager.structures;
    opens com.crawler.manager.structures to java.xml.bind;
    exports com.crawler.manager.concurrency;
}