package main.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import logic.enums.EnumLanguage;
import logic.enums.EnumSoundTheme;
import logic.enums.EnumVisualTheme;

import java.util.prefs.Preferences;

public class SettingsController {

    @FXML
    private ToggleButton syncToggle;

    @FXML
    private ChoiceBox<EnumSoundTheme> soundChoice;

    @FXML
    private ChoiceBox<EnumVisualTheme> themeChoice;

    @FXML
    private ChoiceBox<EnumLanguage> languageChoice;

    @FXML
    private VBox soundSection;

    @FXML
    private HBox soundContent;

    @FXML
    private Label soundChevron;

    @FXML
    private HBox appearanceHeader;

    @FXML
    private VBox appearanceContent;

    @FXML
    private Label appearanceChevron;

    @FXML
    private HBox accountHeader;

    @FXML
    private VBox accountContent;

    @FXML
    private Label accountChevron;

    private final Preferences prefs = Preferences.userNodeForPackage(SettingsController.class);

    private static final String KEY_SYNC = "sync.enabled";
    private static final String KEY_SOUND = "sound.theme";
    private static final String KEY_THEME = "visual.theme";
    private static final String KEY_LANG = "language";

    @FXML
    private void initialize() {

        soundChoice.getItems().addAll(EnumSoundTheme.values());
        themeChoice.getItems().addAll(EnumVisualTheme.values());
        languageChoice.getItems().addAll(EnumLanguage.values());

        boolean sync = prefs.getBoolean(KEY_SYNC, true);
        syncToggle.setSelected(sync);

        String soundName = prefs.get(KEY_SOUND, EnumSoundTheme.FOREST.name());
        try {
            soundChoice.setValue(EnumSoundTheme.valueOf(soundName));
        } catch (Exception e) {
            soundChoice.setValue(EnumSoundTheme.FOREST);
        }

        String themeName = prefs.get(KEY_THEME, EnumVisualTheme.SYSTEM.name());
        try {
            themeChoice.setValue(EnumVisualTheme.valueOf(themeName));
        } catch (Exception e) {
            themeChoice.setValue(EnumVisualTheme.SYSTEM);
        }

        String langName = prefs.get(KEY_LANG, EnumLanguage.CZ.name());
        try {
            languageChoice.setValue(EnumLanguage.valueOf(langName));
        } catch (Exception e) {
            languageChoice.setValue(EnumLanguage.CZ);
        }

        //
        if (appearanceContent != null) {
            appearanceContent.setVisible(false);
            appearanceContent.setManaged(false);
            appearanceChevron.setText("˅");
        }
        if (soundContent != null) {
            soundContent.setVisible(false);
            soundContent.setManaged(false);
            soundChevron.setText("˅");
        }
        if (accountContent != null) {
            accountContent.setVisible(false);
            accountContent.setManaged(false);
            accountChevron.setText("˅");
        }

        // naslouchají na změnu nastavení
        syncToggle.selectedProperty().addListener((obs, oldV, newV) -> prefs.putBoolean(KEY_SYNC, newV));

        soundChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) prefs.put(KEY_SOUND, newV.name());
        });

        themeChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) prefs.put(KEY_THEME, newV.name());

        });

        languageChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) prefs.put(KEY_LANG, newV.name());
        });
    }

    @FXML
    private void handleSync() {
        boolean isSyncEnabled = syncToggle.isSelected();
        System.out.println("Sync: " + (isSyncEnabled ? "enabled" : "disabled"));
        prefs.putBoolean(KEY_SYNC, isSyncEnabled);
    }

    @FXML
    private void handleExpandSound() {
        System.out.println("Sound section clicked - expand/collapse");
        boolean expanded = soundContent.isVisible();
        soundContent.setVisible(!expanded);
        soundContent.setManaged(!expanded);
        soundChevron.setText(expanded ? "˅" : "˄");
    }

    @FXML
    private void handleToggleAppearance() {
        if (appearanceContent == null || appearanceChevron == null) return;
        boolean expanded = appearanceContent.isVisible();
        appearanceContent.setVisible(!expanded);
        appearanceContent.setManaged(!expanded);
        appearanceChevron.setText(expanded ? "˅" : "˄");
    }

    @FXML
    private void handleToggleAccount() {
        if (accountContent == null || accountChevron == null) return;
        boolean expanded = accountContent.isVisible();
        accountContent.setVisible(!expanded);
        accountContent.setManaged(!expanded);
        accountChevron.setText(expanded ? "˅" : "˄");
    }

    // pomáhá kontrolovat, zda je scene
    private javafx.scene.Scene getRoot() {
        if (syncToggle != null && syncToggle.getScene() != null) return syncToggle.getScene();
        if (soundSection != null && soundSection.getScene() != null) return soundSection.getScene();
        if (appearanceHeader != null && appearanceHeader.getScene() != null) return appearanceHeader.getScene();
        if (accountHeader != null && accountHeader.getScene() != null) return accountHeader.getScene();
        return null;
    }
}
