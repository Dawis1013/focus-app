package main.controller;

import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import logic.Settings;
import logic.SoundManager;
import logic.Timer;
import logic.SysTrayHandler;
import logic.User;
import logic.datahandling.AccountSession;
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
        // Automatically updates icons, disables text fields AND MANAGES SOUND.
        timer.isRunningProperty().addListener((obs, oldVal, isRunning) -> {
            updateVisualState(isRunning);
            handleSoundState(isRunning); // <--- TADY SE SPOUŠTÍ/ZASTAVUJE HUDBA
        });

        timer.getCurrentModeProperty().addListener((obs, oldMode, newMode) -> {
            updateModeButtonStyles(newMode);
        });

        // Initial setup
        updateTimeDisplay(timer.getSecondsRemainingProperty().get());
        updateVisualState(timer.isRunning());
        updateModeButtonStyles(timer.getCurrentModeProperty().get());
    }

    /**
     * Řídí přehrávání hudby podle stavu časovače.
     * Načte si aktuální nastavení uživatele (Forest/Rain) a spustí ho.
     */
    private void handleSoundState(boolean isRunning) {
        if (isRunning) {
            // Získáme aktuální nastavení uživatele
            Settings settings = AccountSession.getCurrentUser(User.class)
                    .map(User::getSettings)
                    .orElse(null);

            if (settings != null) {
                // Spustíme zvuk definovaný v nastavení
                SoundManager.getInstance().playTheme(settings.getSoundTheme());
            }
        } else {
            // Pokud časovač neběží (pauza/stop), zastavíme zvuk
            SoundManager.getInstance().stop();
        }
    }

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
        // Zvuk se zastaví automaticky díky listeneru na isRunningProperty
    }

    @FXML
    private void handleShortBreak() {
        timer.setMode(TimerMode.SHORT_BREAK);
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

    private void updateTimeDisplay(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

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

    private boolean parseAndSetCustomTime() {
        try {
            int min = Integer.parseInt(minutesField.getText());
            int sec = Integer.parseInt(secondsField.getText());

            if (min < 0 || sec < 0 || sec > 59) return false;

            timer.setCustomTime(min, sec);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void updateTray(int totalSeconds) {
        String formatted = String.format("%02d:%02d", totalSeconds / 60, totalSeconds % 60);
        String status = timer.isRunning() ? "" : " (PAUZA)";

        Platform.runLater(() -> {
            SysTrayHandler.updateTrayTooltip(formatted + status);
        });
    }
}