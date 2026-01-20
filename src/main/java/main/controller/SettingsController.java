package main.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import logic.PremiumUser;
import logic.Settings;
import logic.SoundManager;
import logic.Timer;
import logic.User;
import logic.enums.Language;
import logic.enums.SoundTheme;
import logic.enums.VisualTheme;
import logic.datahandling.AccountSession;
import main.Start;

import java.util.Arrays;

public class SettingsController {

    @FXML private ToggleButton syncToggle;
    @FXML private ToggleButton muteToggle;
    @FXML private Slider volumeSlider;
    @FXML private Label volumeValueLabel;

    @FXML private ChoiceBox<SoundTheme> soundChoice;
    @FXML private ChoiceBox<VisualTheme> themeChoice;
    @FXML private ChoiceBox<Language> languageChoice;

    @FXML private VBox soundSection;
    @FXML private VBox soundContent;
    @FXML private Label soundChevron;
    @FXML private Label soundLabel;

    @FXML private HBox appearanceHeader;
    @FXML private VBox appearanceContent;
    @FXML private Label appearanceChevron;

    @FXML private HBox accountHeader;
    @FXML private VBox accountContent;
    @FXML private Label accountChevron;

    @FXML
    private void initialize() {
        boolean isPremium = AccountSession.getCurrentUser(PremiumUser.class).isPresent();

        soundChoice.getItems().addAll(Arrays.stream(SoundTheme.values())
                .filter(soundTheme -> isPremium || !soundTheme.isPremium())
                .toList());
        themeChoice.getItems().addAll(Arrays
                .stream(VisualTheme.values())
                .filter(visualTheme -> isPremium || !visualTheme.isPremium())
                .toList());
        languageChoice.getItems().addAll(Language.values());

        loadUserSettings();

        // Inicializace UI stavů (zavřené sekce)
        if (appearanceContent != null) closeSection(appearanceContent, appearanceChevron);
        if (soundContent != null) closeSection(soundContent, soundChevron);
        if (accountContent != null) closeSection(accountContent, accountChevron);

        // --- NOVÁ OPRAVA: Vypnutí ukázky při odchodu z nastavení ---
        if (soundSection != null) {
            soundSection.sceneProperty().addListener((obs, oldScene, newScene) -> {
                // Pokud newScene je null, znamená to, že Settings view bylo odstraněno z okna (uživatel odešel)
                if (newScene == null) {
                    // Pokud ČASOVAČ NEBĚŽÍ, vypneme zvuk (byla to jen ukázka)
                    // Pokud běží, necháme hudbu hrát dál.
                    if (!Timer.getInstance().isRunning()) {
                        SoundManager.getInstance().stop();
                    }
                }
            });
        }
    }

    private void loadUserSettings() {
        Settings settings = AccountSession.getCurrentUser(User.class)
                .map(User::getSettings)
                .orElse(null);

        if (settings == null) {
            System.out.println("[SettingsController] Err: User or settings not found");
            return;
        }

        // --- Načtení hodnot ---
        languageChoice.setValue(settings.getLanguage());
        themeChoice.setValue(settings.getVisualTheme());

        // Nastavíme hodnotu ChoiceBoxu, ale Listener zatím neexistuje
        soundChoice.setValue(settings.getSoundTheme());

        syncToggle.setSelected(true);

        Platform.runLater(() -> applyVisualTheme(settings.getVisualTheme()));

        // --- Logika zvuku ---
        double currentVol = SoundManager.getInstance().getVolume();
        boolean currentMute = SoundManager.getInstance().isMuted();

        if (volumeSlider != null) {
            volumeSlider.setValue(currentVol * 100);
            updateVolumeLabel(currentVol * 100);

            volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
                double volume = newVal.doubleValue() / 100.0;
                SoundManager.getInstance().setVolume(volume);
                updateVolumeLabel(newVal.doubleValue());
            });
        }

        if (muteToggle != null) {
            muteToggle.setSelected(currentMute);
            muteToggle.selectedProperty().addListener((obs, oldVal, isMuted) -> {
                SoundManager.getInstance().setMute(isMuted);
            });
        }

        // Listener pro změnu tématu zvuku (Aktivuje se až po prvotním načtení)
        soundChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null && !newV.equals(oldV)) {
                settings.setSoundTheme(newV);
                SoundManager.getInstance().playTheme(newV); // Spustí ukázku
                System.out.println("[SettingsController] SoundTheme changed to: " + newV);
            }
        });

        // --- Ostatní Listenery ---
        themeChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null && !newV.equals(oldV)) {
                settings.setVisualTheme(newV);
                Platform.runLater(() -> applyVisualTheme(newV));
            }
        });

        languageChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null && !newV.equals(oldV)) {
                settings.setLanguage(newV);
            }
        });
    }

    private void updateVolumeLabel(double val) {
        if (volumeValueLabel != null) {
            volumeValueLabel.setText(Math.round(val) + "%");
        }
    }

    // --- UI Helpers ---
    private void closeSection(VBox content, Label chevron) {
        content.setVisible(false);
        content.setManaged(false);
        chevron.setText("˅");
    }

    private void toggleSection(VBox content, Label chevron) {
        if (content == null) return;
        boolean expanded = content.isVisible();
        content.setVisible(!expanded);
        content.setManaged(!expanded);
        chevron.setText(expanded ? "˅" : "˄");
    }

    @FXML
    private void handleExpandSound() {
        toggleSection(soundContent, soundChevron);
    }

    @FXML
    private void handleToggleAppearance() {
        toggleSection(appearanceContent, appearanceChevron);
    }

    @FXML
    private void handleToggleAccount() {
        toggleSection(accountContent, accountChevron);
    }

    @FXML
    private void handleSync() {
        boolean isSyncEnabled = syncToggle.isSelected();
        System.out.println("Sync: " + (isSyncEnabled ? "povolena" : "zakázána"));
    }

    @FXML
    private void handleLogOut(MouseEvent mouseEvent) {
        SoundManager.getInstance().stop();
        AccountSession.logout();
        try {
            Start.showLoginScreen();
        } catch (Exception e) {
            System.out.println("[SettingsController] Error on logging out: " + e.getMessage());
        }
    }

    private Scene getRoot() {
        Node[] nodes = {syncToggle, soundSection, appearanceHeader, accountHeader};
        for (Node node : nodes) {
            if (node != null && node.getScene() != null) {
                return node.getScene();
            }
        }
        return null;
    }

    private void applyVisualTheme(VisualTheme choice) {
        Scene scene = getRoot();
        if (scene == null) return;

        switch (choice) {
            case DARK -> scene.getRoot().getStyleClass().add("dark-mode");
            case null, default -> scene.getRoot().getStyleClass().removeAll("dark-mode");
        }
    }
}