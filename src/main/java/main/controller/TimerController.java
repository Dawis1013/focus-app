package main.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.Duration;

public class TimerController {

    @FXML
    private TextField minutesField;

    @FXML
    private TextField secondsField;
    
    @FXML
    private Button playPauseButton;

    @FXML
    private Button stopButton;
    
    @FXML
    private ComboBox<String> priorityCombo;
    
    private Timeline timeline;
    private int totalSeconds = 42 * 60; // 42 minutes
    private boolean isRunning = false;
    
    @FXML
    public void initialize() {
        updateTimerDisplay();
        
        // Initialize timeline for countdown
        timeline = new Timeline(
            new KeyFrame(Duration.seconds(1), event -> {
                if (totalSeconds > 0) {
                    totalSeconds--;
                    updateTimerDisplay();
                } else {
                    timeline.stop();
                    isRunning = false;
                }
            })
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
    }
    
    @FXML
    private void handlePlayPause() {
        if (isRunning) {
            timeline.stop();
            isRunning = false;
        } else {
            timeline.play();
            isRunning = true;
        }
    }
    
    @FXML
    private void handleShortBreak() {
        totalSeconds = 5 * 60; // 5 minutes
        updateTimerDisplay();
        timeline.stop();
        isRunning = false;
    }
    
    @FXML
    private void handleFocusTime() {
        totalSeconds = 25 * 60; // 25 minutes
        updateTimerDisplay();
        timeline.stop();
        isRunning = false;
    }
    
    @FXML
    private void handleLongBreak() {
        totalSeconds = 15 * 60; // 15 minutes
        updateTimerDisplay();
        timeline.stop();
        isRunning = false;
    }
    
    private void updateTimerDisplay() {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        minutesField.setText(String.format("%02d", minutes));
        secondsField.setText(String.format("%02d", seconds));
    }
}
