package main.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import logic.PremiumUser;
import logic.Settings;
import logic.User;
import logic.enums.Language;
import logic.enums.SoundTheme;
import logic.enums.VisualTheme;
import logic.datahandling.AccountSession;
import main.Start;

import java.util.Arrays;
import java.util.function.Predicate;

public class SettingsController {

    @FXML private ToggleButton syncToggle;
    @FXML private ChoiceBox<SoundTheme> soundChoice;
    @FXML private ChoiceBox<VisualTheme> themeChoice;
    @FXML private ChoiceBox<Language> languageChoice;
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
        boolean isSyncEnabled = syncToggle.isSelected();
        System.out.println("Synchronizace: " + (isSyncEnabled ? "povolena" : "zakázána"));
        // Zde by se volala synchronizace na server, pokud je k dispozici
        // Zatím se nechává jen lokální
    }

    @FXML
    private void handleExpandSound() {
        if (soundContent == null) return;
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

    private javafx.scene.Scene getRoot() {
        javafx.scene.Node[] nodes = {syncToggle, soundSection, appearanceHeader, accountHeader};
        for (javafx.scene.Node node : nodes) {
            if (node != null && node.getScene() != null) {
                return node.getScene();
            }
        }
        return null;
    }

    private void applyThemeFromChoice(VisualTheme choice) {
        javafx.scene.Scene scene = getRoot();
        if (scene == null) {
            Platform.runLater(() -> {
                javafx.scene.Scene s = getRoot();
                if (s != null) applyThemeInternal(s, choice == VisualTheme.DARK);
            });
            return;
        }
        applyThemeInternal(scene, choice == VisualTheme.DARK);
    }

    private void applyThemeInternal(javafx.scene.Scene scene, boolean dark) {
        if (scene == null || scene.getRoot() == null) return;
        System.out.println("[SettingsController] aplikován dark theme, dark=" + dark);
        javafx.scene.Parent root = scene.getRoot();
        if (dark) {
            if (!root.getStyleClass().contains("dark-mode")) root.getStyleClass().add("dark-mode");
        } else {
            root.getStyleClass().removeAll("dark-mode");
        }

        try {
            root.applyCss();
            root.requestLayout();
            root.lookupAll("*").forEach(javafx.scene.Node::applyCss);
        } catch (Exception ignored) {}

        try {
            if (dark) {
                root.setStyle("-fx-background-color: #121212;");
            } else {
                root.setStyle(null);
            }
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
    }

    private void loadUserSettings() {
        Settings settings = AccountSession.getCurrentUser(User.class)
                .map(User::getSettings)
                .orElse(null);

        if (settings == null) {
            System.out.println("[SettingsController] Uživatel nebo settings nejsou dostupné");
            return;
        }

        // Načíst aktuální hodnoty ze Settings objektu
        languageChoice.setValue(settings.getLanguage());
        themeChoice.setValue(settings.getVisualTheme());
        soundChoice.setValue(settings.getSoundTheme());

        // Nastavit inicializační stav toggleu (zatím bez synchronizace)
        syncToggle.setSelected(true);

        // Okamžitě aplikovat téma po inicializaci
        Platform.runLater(() -> applyThemeFromChoice(settings.getVisualTheme()));

        // Nastavit posluchače pro uložení změn - volání setter metod které samy uloží
        soundChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null && !newV.equals(oldV)) {
                settings.setSoundTheme(newV);
                System.out.println("[SettingsController] Zvukový motiv změněn na: " + newV);
            }
        });

        themeChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null && !newV.equals(oldV)) {
                settings.setVisualTheme(newV);
                // Aplikovat téma okamžitě pro lepší UX (bez čekání na asynchronní save)
                Platform.runLater(() -> applyThemeFromChoice(newV));
                System.out.println("[SettingsController] Vizuální téma změněno na: " + newV);
            }
        });

        languageChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null && !newV.equals(oldV)) {
                settings.setLanguage(newV);
                System.out.println("[SettingsController] Jazyk změněn na: " + newV);
            }
        });

        syncToggle.selectedProperty().addListener((obs, oldV, newV) -> {
            System.out.println("[SettingsController] Synchronizace: " + (newV ? "povolena" : "zakázána"));
            // Zde by se volala synchronizace na server
        });
    }

    @FXML
    private void handleLogOut(MouseEvent mouseEvent) {
        AccountSession.logout();

        try {
            Start.showLoginScreen();
        } catch (Exception e) {
            System.out.println("Chyba při odhlášení: " + e.getMessage());
        }
    }
}
