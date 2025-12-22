package main.controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;

import logic.Timer;
import logic.SysTrayHandler;
import logic.enums.TimerMode;

public class TimerController {

    @FXML private TextField minutesField;
    @FXML private TextField secondsField;
    @FXML private Button playPauseButton;
    @FXML private StackPane playPauseIcon;
    @FXML private ComboBox<String> priorityCombo;

    private final Timer timer = new Timer();

    @FXML
    public void initialize() {
        // Whenever the model ticks, this code runs automatically.
        timer.getSecondsRemainingProperty().addListener((obs, oldVal, newVal) -> {
            updateTimeDisplay(newVal.intValue());
            updateTray(newVal.intValue());
        });

        // Listen for State Changes (Running vs Paused)
        // Automatically updates icons and disables text fields.
        timer.isRunningProperty().addListener((obs, oldVal, isRunning) -> {
            updateVisualState(isRunning);
        });

        // Initial setup
        updateTimeDisplay(timer.getSecondsRemainingProperty().get());
    }

    // --- Button Handlers ---

    @FXML
    private void handlePlayPause() {
        if (timer.isRunning()) {
            timer.pause();
        } else {
            // Read values from text fields in case user edited them manually
            if (parseAndSetCustomTime()) {
                timer.start();
            }
        }
    }

    @FXML
    private void handleStop() {
        timer.reset();
    }

    @FXML
    private void handleShortBreak() {
        timer.setMode(TimerMode.SHORT_BREAK);
        // Optional: Update button styles here to show which mode is active
    }

    @FXML
    private void handleFocusTime() {
        timer.setMode(TimerMode.POMODORO);
    }

    @FXML
    private void handleLongBreak() {
        timer.setMode(TimerMode.LONG_BREAK);
    }

    @FXML
    public void handleTasksToggle(ActionEvent actionEvent) {
        // TODO: Expand/Collapse Task View
    }

    // --- Helper Methods (Private) ---

    private void updateTimeDisplay(int totalSeconds) {
        // Run on UI thread just to be safe (though Properties usually fire on UI thread)
        Platform.runLater(() -> {
            int minutes = totalSeconds / 60;
            int seconds = totalSeconds % 60;

            // Only update text if it's not focused (optional UX choice)
            // or we just force update it because the timer is running.
            minutesField.setText(String.format("%02d", minutes));
            secondsField.setText(String.format("%02d", seconds));
        });
    }

    private void updateVisualState(boolean isRunning) {
        Platform.runLater(() -> {
            // 1. Disable editing while running
            minutesField.setDisable(isRunning);
            secondsField.setDisable(isRunning);

            // 2. Toggle Icon CSS
            playPauseIcon.getStyleClass().removeAll("play-icon", "pause-icon");
            if (isRunning) {
                playPauseIcon.getStyleClass().add("pause-icon");
            } else {
                playPauseIcon.getStyleClass().add("play-icon");
            }
        });
    }

    /**
     * Reads the TextFields, validates them, and pushes to Model.
     * Returns true if successful.
     */
    private boolean parseAndSetCustomTime() {
        try {
            int min = Integer.parseInt(minutesField.getText());
            int sec = Integer.parseInt(secondsField.getText());

            // Basic validation
            if (min < 0 || sec < 0 || sec > 59) return false;

            timer.setCustomTime(min, sec);
            return true;
        } catch (NumberFormatException e) {
            // Handle invalid input (maybe flash red?)
            return false;
        }
    }

    private void updateTray(int totalSeconds) {
        // Keep System Tray logic cleanly separated
        String formatted = String.format("%02d:%02d", totalSeconds / 60, totalSeconds % 60);
        String status = timer.isRunning() ? "" : " (PAUZA)";

        Platform.runLater(() -> {
            SysTrayHandler.updateTrayTooltip(formatted + status);
        });
    }
}