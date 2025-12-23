package main.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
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

import java.util.Optional;

public class MainLayoutController {

    @FXML private Label timerLabel;
    @FXML private Button btnPomodoro;
    @FXML private Button btnShortBreak;
    @FXML private Button btnLongBreak;
    @FXML private VBox taskList;
    @FXML private TextField newTaskField;

    @FXML private ImageView modeIconView;

    // Načítání ikon
    private Image iconWork;
    private Image iconCoffee;
    private final ColorAdjust whiteEffect = new ColorAdjust();

    private static final String ACTIVE_STYLE = "session-type-button-active";
    private static final String INACTIVE_STYLE = "session-type-button";

    @FXML
    public void initialize() {
        System.out.println("Hlavní obrazovka načtena.");
        timerLabel.setText("25:00");
        setActiveButtonStyling(btnPomodoro);

        whiteEffect.setBrightness(1.0); // Efekt pro bílou barvu

        // Bezpečné načtení obrázků
        try {
            iconWork = new Image(getClass().getResourceAsStream("/icon/work.png"));
            iconCoffee = new Image(getClass().getResourceAsStream("/icon/coffee.png"));
        } catch (Exception e) {
            System.err.println("CHYBA: Ikony menu nenalezeny v /icon/! Zkontroluj složku resources.");
        }
    }

    // --- MENU REŽIMŮ (POPUP) ---
    @FXML
    void handleCoffeeClick(MouseEvent event) {
        Popup popup = new Popup();
        popup.setAutoHide(true);

        // Položka PRÁCE
        HBox workItem = createCustomMenuItem("Práce", iconWork);
        workItem.getStyleClass().add("first-item");
        workItem.setOnMouseClicked(e -> {
            if (iconWork != null) modeIconView.setImage(iconWork);
            System.out.println("Režim: Práce");
            popup.hide();
        });

        // Oddělovač
        Region separator = new Region();
        separator.getStyleClass().add("mode-separator");

        // Položka DOMA
        HBox homeItem = createCustomMenuItem("Doma", iconCoffee);
        homeItem.getStyleClass().add("last-item");
        homeItem.setOnMouseClicked(e -> {
            if (iconCoffee != null) modeIconView.setImage(iconCoffee);
            System.out.println("Režim: Doma");
            popup.hide();
        });

        // Kontejner
        VBox popupContainer = new VBox(workItem, separator, homeItem);
        popupContainer.getStyleClass().add("mode-popup-container");

        // !!! KLÍČOVÁ OPRAVA: PŘIDÁNÍ STYLŮ K POPUPU !!!
        try {
            popupContainer.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("Nepodařilo se načíst CSS pro Popup.");
        }

        popup.getContent().add(popupContainer);

        // Zobrazení
        Node source = (Node) event.getSource();
        Bounds bounds = source.localToScreen(source.getBoundsInLocal());
        popup.show(source, bounds.getMinX() - 28, bounds.getMinY() - 125);
    }

    private HBox createCustomMenuItem(String text, Image iconImage) {
        ImageView icon = new ImageView();
        if (iconImage != null && !iconImage.isError()) {
            icon.setImage(iconImage);
            icon.setFitWidth(24);
            icon.setFitHeight(24);
            icon.setEffect(whiteEffect);
        } else {
            // Zástupný prostor, pokud chybí obrázek
            Region placeholder = new Region();
            placeholder.setPrefSize(24, 24);
        }

        Label label = new Label(text);
        label.getStyleClass().add("mode-menu-label");

        HBox itemBox = new HBox(icon, label);
        itemBox.getStyleClass().add("mode-menu-item");
        return itemBox;
    }

    // --- ZBYTEK KÓDU (Úkoly atd.) ---
    @FXML
    private void handleAddTask() {
        String text = newTaskField.getText().trim();
        if (!text.isEmpty()) {
            HBox taskItem = new HBox();
            taskItem.setAlignment(Pos.CENTER_LEFT);
            taskItem.setSpacing(10.0);
            taskItem.getStyleClass().add("task-item");
            Label label = new Label(text);
            label.getStyleClass().add("task-label");
            label.setTextFill(Color.WHITE);
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            CheckBox checkBox = new CheckBox();
            checkBox.setMnemonicParsing(false);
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
        alert.setContentText("Chcete tento úkol smazat ze seznamu?");
        DialogPane dialogPane = alert.getDialogPane();
        try {
            dialogPane.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            dialogPane.getStyleClass().add("my-dialog");
        } catch (Exception e) {}
        ButtonType buttonTypeYes = new ButtonType("Smazat");
        ButtonType buttonTypeNo = new ButtonType("Ponechat");
        alert.getButtonTypes().setAll(buttonTypeYes, buttonTypeNo);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == buttonTypeYes) taskList.getChildren().remove(taskItem);
        else checkBox.setSelected(false);
    }

    @FXML void handlePomodoroClick(ActionEvent event) { timerLabel.setText("25:00"); setActiveButtonStyling(btnPomodoro); }
    @FXML void handleShortBreakClick(ActionEvent event) { timerLabel.setText("05:00"); setActiveButtonStyling(btnShortBreak); }
    @FXML void handleLongBreakClick(ActionEvent event) { timerLabel.setText("15:00"); setActiveButtonStyling(btnLongBreak); }

    private void setActiveButtonStyling(Button activeButton) {
        resetButtonStyle(btnPomodoro); resetButtonStyle(btnShortBreak); resetButtonStyle(btnLongBreak);
        activeButton.getStyleClass().remove(INACTIVE_STYLE);
        if (!activeButton.getStyleClass().contains(ACTIVE_STYLE)) activeButton.getStyleClass().add(ACTIVE_STYLE);
    }
    private void resetButtonStyle(Button button) {
        if (button == null) return;
        button.getStyleClass().remove(ACTIVE_STYLE);
        if (!button.getStyleClass().contains(INACTIVE_STYLE)) button.getStyleClass().add(INACTIVE_STYLE);
    }
    @FXML void handleHomeClick(MouseEvent event) { System.out.println("Domů"); }
    @FXML void handleStatsClick(MouseEvent event) { System.out.println("Statistiky"); }
    @FXML void handleSettingsClick(MouseEvent event) { System.out.println("Nastavení"); }
}