package main.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

// System Tray Importy
import main.Start;
import java.awt.TrayIcon;

// Observer Pattern Importy
import logic.Observer;
import logic.Subject;
import logic.enums.StateChange;
import main.runtime.SysTrayHandler;

import java.util.HashMap;
import java.util.HashSet; // Důležité pro inicializaci Setu!
import java.util.Map;
import java.util.Set;
import static logic.enums.StateChange.RUNTIME_TIMER_CHANGE;


public class TimerController implements Subject {

    @FXML private TextField minutesField;
    @FXML private TextField secondsField;
    @FXML private Button playPauseButton;
    @FXML private Button stopButton;
    @FXML private ComboBox<String> priorityCombo;
    @FXML private StackPane playPauseIcon;

    // --- OPRAVENÁ DEKLARACE: Inicializace Mapy s prázdnými množinami ---
    private final Map<StateChange, Set<Observer>> observers = new HashMap<>() {{
        put(RUNTIME_TIMER_CHANGE, new HashSet<>());
    }};

    private Timeline timeline;
    private int totalSeconds = 0;
    private boolean isRunning = false;
    private boolean isFocusTime = true;
    private static final int FOCUS_DURATION = 60 * 60; // 1 hodina

    @FXML
    public void initialize() {
        totalSeconds = FOCUS_DURATION;
        updateTimerDisplay();
        updatePlayPauseIcon(false);

        // Registrace Observera: setRuntimeInteraction je volán při změně stavu běhu.
        // Tímto je vyřešena chyba NullPointerException.
        this.registerObserver(RUNTIME_TIMER_CHANGE, this::setRuntimeInteraction);

        timeline = new Timeline(
                new KeyFrame(Duration.seconds(1), event -> {
                    if (totalSeconds > 0) {
                        totalSeconds--;
                        updateTimerDisplay();
                        updateTrayTooltip(false);
                    } else {
                        timeline.stop();
                        setRunning(false);
                        handleEndOfBlock();
                    }
                })
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    // setRuntimeInteraction je nyní spuštěn pomocí notifyObservers v setRunning()
    private void setRuntimeInteraction() {
        minutesField.setDisable(isRunning);
        secondsField.setDisable(isRunning);
    }

    @FXML
    private void handlePlayPause() {
        if (isRunning) {
            timeline.stop();
            setRunning(false); // Vyvolá notifyObservers
            updatePlayPauseIcon(false);
            updateTrayTooltip(true);
        } else {
            try {
                int minutes = Integer.parseInt(minutesField.getText());
                int seconds = Integer.parseInt(secondsField.getText());
                totalSeconds = minutes * 60 + seconds;
            } catch (NumberFormatException ignored) {}

            if (totalSeconds > 0) {
                timeline.play();
                setRunning(true); // Vyvolá notifyObservers
                updatePlayPauseIcon(true);
                updateTrayTooltip(false);
            }
        }
    }

    // --- Handlery režimů (Zde by měla být přidána logika pro aktualizaci MODE_CHANGE) ---

    @FXML
    private void handleShortBreak() {
        resetTimer(5 * 60);
        isFocusTime = false;
        // notifyObservers(StateChange.MODE_CHANGE); // Doporučeno přidat
    }

    @FXML
    private void handleFocusTime() {
        resetTimer(FOCUS_DURATION);
        isFocusTime = true;
        // notifyObservers(StateChange.MODE_CHANGE); // Doporučeno přidat
    }

    @FXML
    private void handleLongBreak() {
        resetTimer(15 * 60);
        isFocusTime = false;
        // notifyObservers(StateChange.MODE_CHANGE); // Doporučeno přidat
    }

    @FXML
    public void handleStop() {
        resetTimer(isFocusTime ? FOCUS_DURATION : 5 * 60);
        sendNotification("Časovač Resetován", "Časovač se vrátil na původní hodnotu.");
    }

    public void handleTasksToggle(ActionEvent actionEvent) {
        // TODO: Implementace pro zobrazení/skrytí úkolů
    }

    private void updateTimerDisplay() {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        minutesField.setText(String.format("%02d", minutes));
        secondsField.setText(String.format("%02d", seconds));
    }

    private void handleEndOfBlock() {
        // TODO: Logika pro označení úkolu jako hotového.

        sendNotification("Focus Blok dokončen!", "Čas na pauzu!", TrayIcon.MessageType.WARNING);

        // Přepnutí na další režim (Focus -> Break)
        if (isFocusTime) {
            handleShortBreak();
        } else {
            handleFocusTime();
        }
    }

    private void resetTimer(int duration) {
        timeline.stop();
        setRunning(false);
        totalSeconds = duration;
        updateTimerDisplay();
        updatePlayPauseIcon(false);
        updateTrayTooltip(false);
    }

    private void updatePlayPauseIcon(boolean playing) {
        Platform.runLater(() -> {
            if (playing) {
                playPauseIcon.getStyleClass().remove("/play_button.png");
                playPauseIcon.getStyleClass().add("/pause_button.png");
            } else {
                playPauseIcon.getStyleClass().remove("/pause_button.png");
                playPauseIcon.getStyleClass().add("/play_button.png");
            }
        });
    }

    // --- System Tray Logika ---

    private void updateTrayTooltip(boolean paused) {
        String status = paused ? " (PAUZA)" : "";
        String formattedTime = String.format("%02d:%02d", totalSeconds / 60, totalSeconds % 60);

        Platform.runLater(() -> {
            SysTrayHandler.updateTrayTooltip(formattedTime + status);
        });
    }

    private void sendNotification(String title, String message) {
        sendNotification(title, message, TrayIcon.MessageType.INFO);
    }

    private void sendNotification(String title, String message, TrayIcon.MessageType type) {
        if (SysTrayHandler.getTrayIcon() != null) {
            SysTrayHandler.getTrayIcon().displayMessage(title, message, type);
        }
    }

    // --- Implementace Subject Patternu ---

    @Override
    public void registerObserver(StateChange stateChange, Observer observer) {
        observers.get(stateChange).add(observer);
    }

    private void notifyObservers(StateChange stateChange) {
        for (Observer observer : observers.get(stateChange)) {
            observer.update();
        }
    }

    public void setRunning(boolean running) {
        isRunning = running;
        notifyObservers(RUNTIME_TIMER_CHANGE);
    }
}