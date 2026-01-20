module cz.vse.focusapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.base;
    requires javafx.graphics;
    requires javafx.web;
    requires java.desktop;
    requires java.prefs;
    requires jakarta.persistence;
    requires org.hibernate.orm.core;
    requires spring.security.crypto;
    requires java.naming;
    requires com.fasterxml.jackson.annotation;
    requires com.fasterxml.jackson.databind;
    requires org.apache.commons.logging;
    requires javafx.media;
    /* requires java.util.concurrent; */

    exports main;
    exports main.controller;
    exports logic;
    exports logic.enums;

    // Opens pro JavaFX
    opens main to javafx.fxml;
    opens main.controller to javafx.fxml;
    opens logic.enums to javafx.fxml;

    // Opens pro Hibernate
    opens logic to org.hibernate.orm.core, javafx.fxml;

    exports logic.datahandling;
    opens logic.datahandling to javafx.fxml, org.hibernate.orm.core;
}
