package main.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.util.Duration;
import main.controller.PopupData;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;

public class MainLayoutController {

    @FXML private Label timerLabel;
    @FXML private Button btnPomodoro;
    @FXML private Button btnShortBreak;
    @FXML private Button btnLongBreak;
    @FXML private Button btnPlay;
    @FXML private Region playIconRegion;

    @FXML private VBox taskList;
    @FXML private TextField newTaskField;
    @FXML private ImageView modeIconView;

    private Timeline timeline;
    private int totalSeconds = 25 * 60;
    private boolean isRunning = false;

    private static final String ICON_PLAY = "M 0 0 L 0 24 L 18 12 Z";
    private static final String ICON_PAUSE = "M 0 0 H 8 V 24 H 0 Z M 12 0 H 20 V 24 H 12 Z";
    private static final String ACTIVE_STYLE = "session-type-button-active";
    private static final String INACTIVE_STYLE = "session-type-button";

    private Image iconWork;
    private Image iconCoffee;
    private final ColorAdjust whiteEffect = new ColorAdjust();

    @FXML
    public void initialize() {
        updateTimerLabel();
        setActiveButtonStyling(btnPomodoro);

        whiteEffect.setBrightness(1.0);

        try {
            iconWork = new Image(getClass().getResourceAsStream("/icon/work.png"));
            iconCoffee = new Image(getClass().getResourceAsStream("/icon/coffee.png"));
            updateModeIcon();
        } catch (Exception e) {
            System.err.println("CHYBA: Ikony menu nenalezeny.");
        }

        // --- ÚPRAVA ČASOVAČE ---
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            if (totalSeconds > 0) {
                totalSeconds--;
                updateTimerLabel();

                // ZDE JE ZMĚNA: Pokud běží režim Pomodoro, přičítáme čas do statistik
                if (btnPomodoro.getStyleClass().contains(ACTIVE_STYLE)) {
                    PopupData.getInstance().incrementFocusSeconds();
                }

            } else {
                timeline.stop();
                isRunning = false;
                updatePlayButtonIcon();
                handleTimerFinished();
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    private void updateModeIcon() {
        if (modeIconView == null || iconWork == null || iconCoffee == null) return;
        if (PopupData.getInstance().isWorkMode()) {
            modeIconView.setImage(iconWork);
        } else {
            modeIconView.setImage(iconCoffee);
        }
    }

    @FXML
    void handlePlayPauseClick(ActionEvent event) {
        if (isRunning) {
            timeline.stop();
            isRunning = false;
        } else {
            timeline.play();
            isRunning = true;
        }
        updatePlayButtonIcon();
    }

    private void updateTimerLabel() {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        timerLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    private void updatePlayButtonIcon() {
        if (isRunning) {
            playIconRegion.setStyle("-fx-background-color: white; -fx-shape: '" + ICON_PAUSE + "';");
        } else {
            playIconRegion.setStyle("-fx-background-color: white; -fx-shape: '" + ICON_PLAY + "'; -fx-translate-x: 3;");
        }
    }

    private void handleTimerFinished() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("FocusApp");
        alert.setHeaderText("Hotovo!");
        alert.setContentText("Časovač doběhl do konce.");
        try {
            alert.getDialogPane().getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        } catch (Exception ignored) {}
        alert.show();
    }

    @FXML
    void handlePomodoroClick(ActionEvent event) {
        resetTimer(25 * 60);
        setActiveButtonStyling(btnPomodoro);
    }

    @FXML
    void handleShortBreakClick(ActionEvent event) {
        resetTimer(5 * 60);
        setActiveButtonStyling(btnShortBreak);
    }

    @FXML
    void handleLongBreakClick(ActionEvent event) {
        resetTimer(15 * 60);
        setActiveButtonStyling(btnLongBreak);
    }

    private void resetTimer(int seconds) {
        timeline.stop();
        isRunning = false;
        updatePlayButtonIcon();
        totalSeconds = seconds;
        updateTimerLabel();
    }

    private void setActiveButtonStyling(Button activeButton) {
        resetButtonStyle(btnPomodoro);
        resetButtonStyle(btnShortBreak);
        resetButtonStyle(btnLongBreak);

        activeButton.getStyleClass().remove(INACTIVE_STYLE);
        if (!activeButton.getStyleClass().contains(ACTIVE_STYLE)) {
            activeButton.getStyleClass().add(ACTIVE_STYLE);
        }
    }

    private void resetButtonStyle(Button button) {
        button.getStyleClass().remove(ACTIVE_STYLE);
        if (!button.getStyleClass().contains(INACTIVE_STYLE)) {
            button.getStyleClass().add(INACTIVE_STYLE);
        }
    }

    @FXML
    private void handleAddTask() {
        String text = newTaskField.getText().trim();
        if (!text.isEmpty()) {
            HBox taskItem = new HBox();
            taskItem.setAlignment(Pos.CENTER_LEFT);
            taskItem.setSpacing(10);
            taskItem.getStyleClass().add("task-item");

            Label label = new Label(text);
            label.getStyleClass().add("task-label");
            label.setTextFill(Color.WHITE);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            CheckBox checkBox = new CheckBox();
            checkBox.setOnAction(e -> {
                if (checkBox.isSelected()) showDeleteConfirmation(taskItem, checkBox);
            });

            taskItem.getChildren().addAll(label, spacer, checkBox);
            taskList.getChildren().add(taskItem);
            newTaskField.clear();
        }
    }

    private void showDeleteConfirmation(HBox taskItem, CheckBox checkBox) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("FocusApp");
        alert.setHeaderText("Úkol splněn!");
        alert.setContentText("Chcete tento úkol archivovat?");

        try {
            alert.getDialogPane().getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            alert.getDialogPane().getStyleClass().add("my-dialog");
        } catch (Exception ignored) {}

        ButtonType yes = new ButtonType("Archivovat");
        ButtonType no = new ButtonType("Ponechat");
        alert.getButtonTypes().setAll(yes, no);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == yes) {
            taskList.getChildren().remove(taskItem);
            PopupData.getInstance().incrementCompletedTasks();
        } else {
            checkBox.setSelected(false);
        }
    }

    // --- POPUP MENU ---
    @FXML
    void handleCoffeeClick(MouseEvent event) {
        Popup popup = new Popup();
        popup.setAutoHide(true);

        HBox workItem = createCustomMenuItem("Práce", iconWork);
        workItem.getStyleClass().add("first-item");
        workItem.setOnMouseClicked(e -> {
            PopupData.getInstance().setWorkMode(true);
            updateModeIcon();
            popup.hide();
        });

        Region separator = new Region();
        separator.getStyleClass().add("mode-separator");

        HBox homeItem = createCustomMenuItem("Doma", iconCoffee);
        homeItem.getStyleClass().add("last-item");
        homeItem.setOnMouseClicked(e -> {
            PopupData.getInstance().setWorkMode(false);
            updateModeIcon();
            popup.hide();
        });

        VBox popupContainer = new VBox(workItem, separator, homeItem);
        popupContainer.getStyleClass().add("mode-popup-container");

        try {
            popupContainer.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        } catch (Exception ignored) {}

        popup.getContent().add(popupContainer);

        Node source = (Node) event.getSource();
        Bounds bounds = source.localToScreen(source.getBoundsInLocal());
        popup.show(source, bounds.getMinX() - 22, bounds.getMinY() - 128);
    }

    private HBox createCustomMenuItem(String text, Image iconImage) {
        ImageView icon = new ImageView(iconImage);
        icon.setFitWidth(24);
        icon.setFitHeight(24);
        icon.setEffect(whiteEffect);

        Label label = new Label(text);
        label.getStyleClass().add("mode-menu-label");

        HBox item = new HBox(icon, label);
        item.getStyleClass().add("mode-menu-item");
        item.setAlignment(Pos.CENTER_LEFT);
        return item;
    }

    // --- NAVIGACE ---
    @FXML
    void handleHomeClick(MouseEvent event) {
        navigate(event, "/fxml/MainLayout.fxml");
    }

    @FXML
    void handleStatsClick(MouseEvent event) {
        navigate(event, "/fxml/Statistics.fxml");
    }

    @FXML
    void handleSettingsClick(MouseEvent event) {
        navigate(event, "/fxml/Settings.fxml");
    }

    private void navigate(MouseEvent event, String fxmlPath) {
        try {
            URL resource = getClass().getResource(fxmlPath);
            if (resource == null) {
                resource = getClass().getResource(fxmlPath.replace("/fxml/", "/"));
            }
            if (resource == null) {
                System.err.println("!!! CHYBA: Soubor FXML nebyl nalezen: " + fxmlPath);
                return;
            }

            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setWidth(430);
            stage.setHeight(900);
            stage.setResizable(false);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}