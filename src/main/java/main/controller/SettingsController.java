package main.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import logic.enums.EnumLanguage;
import logic.enums.EnumSoundTheme;
import logic.enums.EnumVisualTheme;
import logic.datahandling.AccountSession;

import java.util.prefs.Preferences;

public class SettingsController {

    @FXML private ToggleButton syncToggle;
    @FXML private ChoiceBox<EnumSoundTheme> soundChoice;
    @FXML private ChoiceBox<EnumVisualTheme> themeChoice;
    @FXML private ChoiceBox<EnumLanguage> languageChoice;
    @FXML private VBox soundSection;
    @FXML private HBox soundContent;
    @FXML private Label soundChevron;
    @FXML private Label soundLabel;
    @FXML private HBox appearanceHeader;
    @FXML private VBox appearanceContent;
    @FXML private Label appearanceChevron;
    @FXML private HBox accountHeader;
    @FXML private VBox accountContent;
    @FXML private Label accountChevron;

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

        loadUserSettings();

        // Nastavit výchozí viditelnost rozbalovacích sekcí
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
    }

    @FXML
    private void handleSync() {
        // Zpracovat synchronizaci dat
        boolean isSyncEnabled = syncToggle.isSelected();
        System.out.println("Synchronizace: " + (isSyncEnabled ? "povolena" : "zakázána"));
        prefs.putBoolean(KEY_SYNC, isSyncEnabled);
    }

    @FXML
    private void handleExpandSound() {
        // Rozbaleníka skrytí sekce zvuku
        System.out.println("Zvuková sekce kliknuta - rozbalit/sbalit");
        boolean expanded = soundContent.isVisible();
        soundContent.setVisible(!expanded);
        soundContent.setManaged(!expanded);
        soundChevron.setText(expanded ? "˅" : "˄");
    }

    @FXML
    private void handleToggleAppearance() {
        // Rozbaleníka skrytí sekce vzhledu
        if (appearanceContent == null || appearanceChevron == null) return;
        boolean expanded = appearanceContent.isVisible();
        appearanceContent.setVisible(!expanded);
        appearanceContent.setManaged(!expanded);
        appearanceChevron.setText(expanded ? "˅" : "˄");
    }

    @FXML
    private void handleToggleAccount() {
        // Rozbaleníka skrytí sekce účtu
        if (accountContent == null || accountChevron == null) return;
        boolean expanded = accountContent.isVisible();
        accountContent.setVisible(!expanded);
        accountContent.setManaged(!expanded);
        accountChevron.setText(expanded ? "˅" : "˄");
    }

    // Pomocná metoda pro získání Scene (nebo null, pokud není dostupná)
    private javafx.scene.Scene getRoot() {
        // Pokusit se získat Scene z libovolného prvku v hierarchii
        javafx.scene.Node[] nodes = {syncToggle, soundSection, appearanceHeader, accountHeader};
        for (javafx.scene.Node node : nodes) {
            if (node != null && node.getScene() != null) {
                return node.getScene();
            }
        }
        return null;
    }

    // PŘEPÍNÁNÍ TÉMAT - pomocné metody
    private void applyThemeFromChoice(EnumVisualTheme choice) {
        // Aplikovat vybrané téma - light nebo dark
        boolean dark = choice == EnumVisualTheme.DARK;
        javafx.scene.Scene scene = getRoot();
        if (scene == null) {
            // Scene není dostupná - počkat a zkusit znovu
            Platform.runLater(() -> {
                javafx.scene.Scene s = getRoot();
                if (s != null) applyThemeInternal(s, dark);
            });
            return;
        }
        applyThemeInternal(scene, dark);
    }

    private void applyThemeInternal(javafx.scene.Scene scene, boolean dark) {
        // Interní metoda pro aplikaci tématu
        if (scene == null || scene.getRoot() == null) return;
        System.out.println("[SettingsController] aplikován dark theme, dark=" + dark + ", root styly před=" + scene.getRoot().getStyleClass());
        javafx.scene.Parent root = scene.getRoot();
        if (dark) {
            // Přidat třídu pro tmavý režim
            if (!root.getStyleClass().contains("dark-mode")) root.getStyleClass().add("dark-mode");
            System.out.println("[SettingsController] přidán 'dark-mode' class do rootu");
        } else {
            // Odebrat třídu pro tmavý režim
            root.getStyleClass().removeAll("dark-mode");
            System.out.println("[SettingsController] odstraněn 'dark-mode' class z rootu");
        }
        // Vynutit znovu aplikování CSS a přelayoutování pro zajištění vizuální aktualizace
        try {
            root.applyCss();
            root.requestLayout();
            root.lookupAll("*").forEach(javafx.scene.Node::applyCss);
        } catch (Exception ignored) {}

        // INLINE ZÁLOŽNÍ STYLY pro případ, že by CSS selektory nestačily
        try {
            if (dark) {
                // Tmavý režim - nastavit background
                root.setStyle("-fx-background-color: #121212;");
            } else {
                // Světlý režim - odebrat background
                root.setStyle(null);
            }
            // Aplikovat inline styly na konkrétní třídy prvků
            root.lookupAll(".header").forEach(node -> {
                if (dark) node.setStyle("-fx-background-color: linear-gradient(to bottom right, #2b2b33 0%, #1f1f24 100%); -fx-background-radius:10px;"); else node.setStyle(null);
            });
            root.lookupAll(".navbar").forEach(node -> {
                if (dark) node.setStyle("-fx-background-color: linear-gradient(to bottom right, #2a243d 0%, #2a243d 100%);"); else node.setStyle(null);
            });
            root.lookupAll(".settings-section-expanded").forEach(node -> {
                if (dark) node.setStyle("-fx-background-color: linear-gradient(to bottom right, #252528 0%, #17171a 100%); -fx-border-color: rgba(255,255,255,0.06);"); else node.setStyle(null);
            });
            root.lookupAll(".settings-section-collapsed").forEach(node -> {
                if (dark) node.setStyle("-fx-background-color: linear-gradient(to right, #3a3550 14.29%, #222127 85.71%); -fx-border-color: rgba(255,255,255,0.06);"); else node.setStyle(null);
            });
            root.lookupAll(".header-logo").forEach(node -> {
                if (dark) node.setStyle("-fx-background-color: #2b2b33;"); else node.setStyle(null);
            });
            root.lookupAll(".header-title").forEach(node -> {
                if (dark) node.setStyle("-fx-text-fill: #ffffff;"); else node.setStyle(null);
            });
            root.lookupAll(".choice-box").forEach(node -> {
                if (dark) node.setStyle("-fx-background-color: #1e1e22; -fx-border-color: #333; -fx-text-fill: #fff;"); else node.setStyle(null);
            });
            root.lookupAll(".nav-icon-coffee, .nav-icon-home, .nav-icon-stats, .nav-icon-settings").forEach(node -> {
                if (dark) node.setStyle("-fx-border-color: #cfc7ff;"); else node.setStyle(null);
            });
        } catch (Exception e) {
            System.out.println("[SettingsController] záložní inline styly selhaly: " + e.getMessage());
        }

        System.out.println("[SettingsController] applyThemeInternal dokončeno, root styly po=" + scene.getRoot().getStyleClass());
    }

    private void loadUserSettings() {
        languageChoice.setValue(AccountSession.getCurrentUser().getSettings().getLanguage());
        themeChoice.setValue(AccountSession.getCurrentUser().getSettings().getVisualTheme());
        soundChoice.setValue(AccountSession.getCurrentUser().getSettings().getSoundTheme());


        // Načíst synchronizaci z Preferences
        boolean sync = prefs.getBoolean(KEY_SYNC, true);
        syncToggle.setSelected(sync);

        // Načíst zvukový motiv
        String soundName = prefs.get(KEY_SOUND, EnumSoundTheme.FOREST.name());
        try {
            soundChoice.setValue(EnumSoundTheme.valueOf(soundName));
            AccountSession.getCurrentUser().getSettings().setSoundTheme(EnumSoundTheme.valueOf(soundName));
        } catch (Exception e) {
            soundChoice.setValue(EnumSoundTheme.FOREST);
        }

        // Načíst vizuální motiv
        String themeName = prefs.get(KEY_THEME, EnumVisualTheme.SYSTEM.name());
        try {
            themeChoice.setValue(EnumVisualTheme.valueOf(themeName));
            AccountSession.getCurrentUser().getSettings().setVisualTheme(EnumVisualTheme.valueOf(themeName));
        } catch (Exception e) {
            themeChoice.setValue(EnumVisualTheme.SYSTEM);
        }

        // Načíst jazyk
        String langName = prefs.get(KEY_LANG, EnumLanguage.CZ.name());
        try {
            languageChoice.setValue(EnumLanguage.valueOf(langName));
            AccountSession.getCurrentUser().getSettings().setLanguage(EnumLanguage.valueOf(langName));
        } catch (Exception e) {
            languageChoice.setValue(EnumLanguage.SYSTEM);
        }

        // Nastavit posluchače pro uložení změn do Preferences
        syncToggle.selectedProperty().addListener((obs, oldV, newV) -> prefs.putBoolean(KEY_SYNC, newV));

        soundChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) prefs.put(KEY_SOUND, newV.name());
        });

        themeChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                prefs.put(KEY_THEME, newV.name());
                // Aplikovat téma - Scene bude dostupná po načtení do MainLayout
                Platform.runLater(() -> applyThemeFromChoice(newV));
            }
        });

        languageChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) prefs.put(KEY_LANG, newV.name());
        });
    }
}
