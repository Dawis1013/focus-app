package main.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextInputDialog;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import logic.FocusMode;
import logic.RegisteredUser;
import logic.Timer;
import logic.datahandling.AccountSession;

import java.util.List;
import java.util.Optional;

public class MainLayoutController {
    
    @FXML private Label headerTitle;
    @FXML private StackPane contentPane;
    @FXML private StackPane homeIndicator;
    @FXML private StackPane statsIndicator;
    @FXML private StackPane settingsIndicator;
    @FXML private ImageView modeIconView;

    private Popup popupFocusModes;
    private static final String DEFAULT_FOCUS_MODE = "Domov";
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

    @FXML
    void handleCoffeeClick(MouseEvent event) {
        if (Timer.getInstance().isRunning()) {
            System.out.println("[MainLayoutController] Err: Timer is currently active");
            return;
        }

        Optional<RegisteredUser> userOptional = AccountSession.getCurrentUser(RegisteredUser.class);
        if (userOptional.isEmpty()) {
            System.out.println("[MainLayoutController] Err: User not registered.");
            return;
        }
        RegisteredUser user = userOptional.get();

        if (popupFocusModes != null && popupFocusModes.isShowing()) {
            popupFocusModes.hide();
            popupFocusModes = null; // Clear reference
            return;
        }

        popupFocusModes = new Popup();
        popupFocusModes.setAutoHide(true);
        popupFocusModes.setOnHiding(e -> popupFocusModes = null);

        VBox popupContainer = new VBox();
        popupContainer.getStyleClass().add("mode-popup-container");

        List<FocusMode> modes = user.getFocusModes();
        boolean canAddMore = modes.size() <= 5;

        for (int i = 0, size = modes.size(); i < size; i++) {
            FocusMode mode = modes.get(i);
            boolean isDefault = mode.getName().equals(DEFAULT_FOCUS_MODE);

            Image icon = (mode.getName().equalsIgnoreCase("Práce") ? iconWork : iconCoffee);
            HBox item = createCustomMenuItem(mode.getName(), icon);

            if (i == 0) item.getStyleClass().add("first-item");
            if (!canAddMore && i == size - 1) item.getStyleClass().add("last-item");
            if (mode.equals(user.getCurrentFocusMode())) item.getStyleClass().add("mode-menu-item-active");

            // Interaction
            item.setOnMouseClicked(e -> {
                if (e.getButton() == MouseButton.PRIMARY) {
                    // Left click: Select Mode
                    user.setCurrentFocusMode(mode);
                    updateModeIcon();
                    popupFocusModes.hide();
                } else if (e.getButton() == MouseButton.SECONDARY) {
                    if (isDefault) {
                        System.out.println("[MainLayoutController] Err: Cannot delete default FocusMode");
                        return;
                    }

                    ContextMenu cm = new ContextMenu();
                    MenuItem deleteItem = new MenuItem("Smazat: " + mode.getName());
                    deleteItem.setOnAction(ev -> {
                        handleDeleteMode(user, mode);
                        popupFocusModes.hide();
                    });
                    cm.getItems().add(deleteItem);
                    cm.show(item, e.getScreenX(), e.getScreenY());
                }
            });
            popupContainer.getChildren().add(item);
        }

        if (canAddMore) {
            Region separator = new Region();
            separator.getStyleClass().add("mode-separator");
            popupContainer.getChildren().add(separator);

            HBox addItem = createCustomMenuItem("Nové...", iconCoffee);
            addItem.getStyleClass().add("last-item");
            addItem.setOnMouseClicked(e -> {
                popupFocusModes.hide();
                showAddModeDialog(user);
            });
            popupContainer.getChildren().add(addItem);
        }

        try {
            popupContainer.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        } catch (Exception ignored) {}

        popupFocusModes.getContent().add(popupContainer);

        Node source = (Node) event.getSource();
        Bounds bounds = source.localToScreen(source.getBoundsInLocal());
        // Adjust Y based on item count to keep it above the button, or fixed offset
        popupFocusModes.show(source, bounds.getMinX() - 22, bounds.getMinY() - (35 + (popupContainer.getChildren().size() * 40)));
    }

    private void handleDeleteMode(RegisteredUser user, FocusMode mode) {
        user.getFocusModes().remove(mode);

        if (user.getCurrentFocusMode().equals(mode)) {
            FocusMode defaultMode = user.getFocusModes().stream()
                    .findFirst()
                    .orElse(null);

            if (defaultMode != null) {
                user.setCurrentFocusMode(defaultMode);
            } else {
                // Fallback if 'Domov' was somehow lost (shouldn't happen based on logic)
                if (!user.getFocusModes().isEmpty()) {
                    user.setCurrentFocusMode(user.getFocusModes().iterator().next());
                }
            }
        }
        updateModeIcon();
    }

    private void showAddModeDialog(RegisteredUser user) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nový režim");
        dialog.setHeaderText("Vytvořit nový režim soustředění");
        dialog.setContentText("Název:");

        // Apply styles if you have them, otherwise use default
        dialog.showAndWait().ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                FocusMode newMode = new FocusMode(name.trim());
                user.getFocusModes().add(newMode);
                // auto-switch
                user.setCurrentFocusMode(newMode);
                updateModeIcon();
            }
        });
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

        Optional<RegisteredUser> userOpt = AccountSession.getCurrentUser(RegisteredUser.class);
        if (userOpt.isPresent()) {
            FocusMode current = userOpt.get().getCurrentFocusMode();
            if (current != null && "Práce".equalsIgnoreCase(current.getName())) {
                modeIconView.setImage(iconWork);
            } else {
                modeIconView.setImage(iconCoffee);
            }
        } else {
            // Default fallback if no user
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
