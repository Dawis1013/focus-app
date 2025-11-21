package main.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainLayoutController {
    
    @FXML
    private Label headerTitle;
    
    @FXML
    private StackPane contentPane;
    
    @FXML
    private VBox homeButton;
    
    @FXML
    private VBox statsButton;
    
    @FXML
    private VBox settingsButton;
    
    @FXML
    private StackPane homeIndicator;
    
    @FXML
    private StackPane statsIndicator;
    
    @FXML
    private StackPane settingsIndicator;
    
    @FXML
    public void initialize() {
        // Load timer view by default
        loadView("Timer.fxml", "Rozcvička");
        updateIndicators(homeIndicator);
    }
    
    @FXML
    private void handleHomeClick() {
        loadView("Timer.fxml", "Rozcvička");
        updateIndicators(homeIndicator);
    }
    
    @FXML
    private void handleStatsClick() {
        loadView("Statistics.fxml", "Statistiky");
        updateIndicators(statsIndicator);
    }
    
    @FXML
    private void handleSettingsClick() {
        loadView("Settings.fxml", "Nastavení");
        updateIndicators(settingsIndicator);
    }
    
    @FXML
    private void handleCoffeeClick() {
        System.out.println("Coffee mode activated!");
    }
    
    private void loadView(String fxmlFile, String title) {
        try {
            Parent view = FXMLLoader.load(
                getClass().getResource("/fxml/" + fxmlFile)
            );
            contentPane.getChildren().clear();
            contentPane.getChildren().add(view);
            headerTitle.setText(title);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void updateIndicators(StackPane activeIndicator) {
        homeIndicator.getStyleClass().clear();
        statsIndicator.getStyleClass().clear();
        settingsIndicator.getStyleClass().clear();
        
        homeIndicator.getStyleClass().add("nav-indicator-hidden");
        statsIndicator.getStyleClass().add("nav-indicator-hidden");
        settingsIndicator.getStyleClass().add("nav-indicator-hidden");
        
        activeIndicator.getStyleClass().clear();
        activeIndicator.getStyleClass().add("nav-indicator");
    }
}
