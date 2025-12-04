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

    exports main;
    exports main.controller;
    exports logic;
    exports logic.enums;

    opens logic to javafx.fxml;
    opens main to javafx.fxml;
    opens logic.enums to javafx.fxml;
    opens main.controller to javafx.fxml;
    exports main.runtime;
    opens main.runtime to javafx.fxml;
}
