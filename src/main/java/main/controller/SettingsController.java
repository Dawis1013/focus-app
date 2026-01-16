package main.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.stage.Stage;
import logic.enums.EnumVisualTheme;
import main.controller.PopupData;

import java.io.IOException;
import java.net.URL;
import java.util.function.Consumer;
import java.util.prefs.Preferences;

public class SettingsController {

    // --- FXML PRVKY NASTAVENÍ ---
    @FXML private ToggleButton darkModeToggle;
    @FXML private ToggleButton muteToggle;
    @FXML private Slider volumeSlider;
    @FXML private Label volumeValueLabel;
    @FXML private ToggleButton syncToggle;

    @FXML private VBox appearanceContent;
    @FXML private Label appearanceChevron;
    @FXML private VBox soundContent;
    @FXML private Label soundChevron;
    @FXML private VBox accountContent;
    @FXML private Label accountChevron;

    // --- FXML PRVKY NAVIGACE ---
    @FXML private ImageView modeIconView;

    // --- PROMĚNNÉ ---
    private final Preferences prefs = Preferences.userNodeForPackage(SettingsController.class);
    private static final String KEY_THEME = "visual.theme";
    private static final String KEY_SYNC = "sync.enabled";

    private Image iconWork;
    private Image iconCoffee;
    private final ColorAdjust whiteEffect = new ColorAdjust();

    @FXML
    private void initialize() {
        whiteEffect.setBrightness(1.0);

        // 1. Načtení ikon pro navigaci
        try {
            iconWork = new Image(getClass().getResourceAsStream("/icon/work.png"));
            iconCoffee = new Image(getClass().getResourceAsStream("/icon/coffee.png"));
            updateBottomIcon();
        } catch (Exception e) {
            System.err.println("Chyba načítání ikon v SettingsController.");
        }

        // 2. Logika Nastavení (stávající kód)
        String themeName = prefs.get(KEY_THEME, EnumVisualTheme.SYSTEM.name());
        boolean isDark = EnumVisualTheme.DARK.name().equals(themeName);
        if (darkModeToggle != null) darkModeToggle.setSelected(isDark);

        if (volumeSlider != null) {
            volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
                if (volumeValueLabel != null) {
                    volumeValueLabel.setText(String.format("%.0f%%", newVal.doubleValue()));
                }
            });
        }

        boolean sync = prefs.getBoolean(KEY_SYNC, true);
        if (syncToggle != null) syncToggle.setSelected(sync);

        Platform.runLater(() -> applyTheme(isDark));
    }

    // --- LOGIKA NASTAVENÍ ---
    @FXML
    private void handleDarkModeToggle() {
        boolean isSelected = darkModeToggle.isSelected();
        EnumVisualTheme newTheme = isSelected ? EnumVisualTheme.DARK : EnumVisualTheme.LIGHT;
        prefs.put(KEY_THEME, newTheme.name());
        applyTheme(isSelected);
    }

    @FXML
    private void handleSync() {
        prefs.putBoolean(KEY_SYNC, syncToggle.isSelected());
    }

    @FXML private void handleToggleAppearance() { toggleSection(appearanceContent, appearanceChevron); }
    @FXML private void handleExpandSound() { toggleSection(soundContent, soundChevron); }
    @FXML private void handleToggleAccount() { toggleSection(accountContent, accountChevron); }

    private void toggleSection(VBox content, Label chevron) {
        if (content == null || chevron == null) return;
        boolean isVisible = content.isVisible();
        content.setVisible(!isVisible);
        content.setManaged(!isVisible);
        chevron.setText(isVisible ? "˅" : "˄");
    }

    private void applyTheme(boolean isDark) {
        if (darkModeToggle == null || darkModeToggle.getScene() == null) return;
        javafx.scene.Parent root = darkModeToggle.getScene().getRoot();
        if (isDark) {
            if (!root.getStyleClass().contains("dark-mode")) root.getStyleClass().add("dark-mode");
        } else {
            root.getStyleClass().remove("dark-mode");
        }
    }

    // ============================
    //        NAVIGACE A POPUP
    // ============================

    private void updateBottomIcon() {
        if (modeIconView == null || iconWork == null || iconCoffee == null) return;
        if (PopupData.getInstance().isWorkMode()) {
            modeIconView.setImage(iconWork);
        } else {
            modeIconView.setImage(iconCoffee);
        }
    }

    @FXML
    void handleCoffeeClick(MouseEvent event) {
        Consumer<Boolean> onSelect = (selectedIsWork) -> {
            PopupData.getInstance().setWorkMode(selectedIsWork);
            updateBottomIcon();
        };

        Popup popup = createPopup(onSelect);
        Node source = (Node) event.getSource();
        Bounds bounds = source.localToScreen(source.getBoundsInLocal());
        popup.show(source, bounds.getMinX() - 22, bounds.getMinY() - 128);
    }

    private Popup createPopup(Consumer<Boolean> onAction) {
        Popup popup = new Popup();
        popup.setAutoHide(true);

        HBox workItem = createCustomMenuItem("Práce", iconWork);
        workItem.getStyleClass().add("first-item");
        workItem.setOnMouseClicked(e -> {
            onAction.accept(true);
            popup.hide();
        });

        Region separator = new Region();
        separator.getStyleClass().add("mode-separator");

        HBox homeItem = createCustomMenuItem("Doma", iconCoffee);
        homeItem.getStyleClass().add("last-item");
        homeItem.setOnMouseClicked(e -> {
            onAction.accept(false);
            popup.hide();
        });

        VBox popupContainer = new VBox(workItem, separator, homeItem);
        popupContainer.getStyleClass().add("mode-popup-container");

        try {
            popupContainer.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        } catch (Exception ignored) {}

        popup.getContent().add(popupContainer);
        return popup;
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

    @FXML void handleHomeClick(MouseEvent event) { navigate(event, "/fxml/MainLayout.fxml"); }
    @FXML void handleStatsClick(MouseEvent event) { navigate(event, "/fxml/Statistics.fxml"); }
    @FXML void handleSettingsClick(MouseEvent event) { navigate(event, "/fxml/Settings.fxml"); }

    private void navigate(MouseEvent event, String fxmlPath) {
        try {
            URL resource = getClass().getResource(fxmlPath);
            if (resource == null) resource = getClass().getResource(fxmlPath.replace("/fxml/", "/"));
            if (resource == null) return;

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