package main.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import logic.RegisteredUser;
import logic.datahandling.AccountSession;

public class MainLayoutController {
    
    @FXML private Label headerTitle;
    @FXML private StackPane contentPane;
    @FXML private StackPane homeIndicator;
    @FXML private StackPane statsIndicator;
    @FXML private StackPane settingsIndicator;
    @FXML private ImageView modeIconView;

    private Image iconWork;
    private Image iconCoffee;
    private final ColorAdjust whiteEffect = new ColorAdjust();
    
    @FXML
    public void initialize() {
        try {
            iconWork = new Image(getClass().getResourceAsStream("/icon/work.png"));
            iconCoffee = new Image(getClass().getResourceAsStream("/icon/coffee.png"));
            updateModeIcon();
        } catch (Exception e) {
            System.err.println("[MainLayoutController] Err: Icon image not found.");
        }
        whiteEffect.setBrightness(1.0);

        // Load timer view by default
        handleHomeClick();


    }
    
    @FXML
    private void handleHomeClick() {
        loadView("Timer.fxml", "Časovač");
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

    //TODO naimplementovat správně merge
    @FXML
    void handleCoffeeClick(MouseEvent event) {
        if (AccountSession.getCurrentUser(RegisteredUser.class).isEmpty()) {
            System.out.println("[MainLayoutController] Err: User not registered.");
            //return;
        }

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

    private void updateModeIcon() {
        if (modeIconView == null || iconWork == null || iconCoffee == null) return;
        if (PopupData.getInstance().isWorkMode()) {
            modeIconView.setImage(iconWork);
        } else {
            modeIconView.setImage(iconCoffee);
        }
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
