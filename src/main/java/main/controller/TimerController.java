package main.controller;

import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import logic.Timer;
import logic.SysTrayHandler;
import logic.enums.TimerMode;

import java.util.Map;

public class TimerController {
    @FXML private Button shortBreakButton;
    @FXML private Button pomodoroButton;
    @FXML private Button longBreakButton;

    @FXML private TextField minutesField;
    @FXML private TextField secondsField;

    @FXML private Button playPauseButton;
    @FXML private ImageView playPauseIcon;
    @FXML private Button stopButton;

    private static final PseudoClass ACTIVE_MODE = PseudoClass.getPseudoClass("active-mode");
    private Map<TimerMode, Button> modeButtons;

    private Image playIcon;
    private Image pauseIcon;

    private final Timer timer = Timer.getInstance();

    @FXML
    public void initialize() {
        playIcon = new Image(getClass().getResourceAsStream("/icon/play_button.png"));
        pauseIcon = new Image(getClass().getResourceAsStream("/icon/pause_button.png"));

        modeButtons = Map.of(
                TimerMode.SHORT_BREAK, shortBreakButton,
                TimerMode.POMODORO, pomodoroButton,
                TimerMode.LONG_BREAK, longBreakButton
        );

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

        timer.getCurrentModeProperty().addListener((obs, oldMode, newMode) -> {
            updateModeButtonStyles(newMode);
        });

        // Initial setup
        updateTimeDisplay(timer.getSecondsRemainingProperty().get());
        updateVisualState(timer.isRunning());
        updateModeButtonStyles(timer.getCurrentModeProperty().get());
    }

    // --- Button Handlers ---

    @FXML
    private void handlePlayPause() {
        if (timer.isRunning()) {
            timer.pause();
        } else {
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
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

        // Only update text if it's not focused (optional UX choice)
        // or we just force update it because the timer is running.
        minutesField.setText(String.format("%02d", minutes));
        secondsField.setText(String.format("%02d", seconds));
    }

    private void updateVisualState(boolean isRunning) {
        Platform.runLater(() -> {
            shortBreakButton.setDisable(isRunning);
            pomodoroButton.setDisable(isRunning);
            longBreakButton.setDisable(isRunning);

            minutesField.setDisable(isRunning);
            secondsField.setDisable(isRunning);

            stopButton.setDisable(!isRunning);
            playPauseIcon.setImage(isRunning ? pauseIcon : playIcon);

        });
    }

    private void updateModeButtonStyles(TimerMode activeMode) {
        modeButtons.forEach((mode, btn) ->
                btn.pseudoClassStateChanged(ACTIVE_MODE, mode == activeMode)
        );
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