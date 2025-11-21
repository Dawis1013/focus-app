package main.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.MouseEvent;

public class SettingsController {
    
    @FXML
    private ToggleButton darkModeToggle;
    
    @FXML
    private ToggleButton syncToggle;
    
    @FXML
    private void handleDarkMode() {
        boolean isDarkMode = darkModeToggle.isSelected();
        System.out.println("Dark mode: " + (isDarkMode ? "enabled" : "disabled"));
        // TODO: Implement dark mode theme switching
    }
    
    @FXML
    private void handleSync() {
        boolean isSyncEnabled = syncToggle.isSelected();
        System.out.println("Sync: " + (isSyncEnabled ? "enabled" : "disabled"));
    }
    
    @FXML
    private void handleExpandSound(MouseEvent event) {
        System.out.println("Sound section clicked - expand/collapse");
        // TODO: Implement accordion expand/collapse
    }
}
