package main.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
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

public class SettingsController {

    @FXML private ToggleButton syncToggle;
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
        if (scene == null) {
            Platform.runLater(() -> {
                Scene s = getRoot();
                if (s != null) System.out.println("[SettingsController] Err: No scene found.");
            });
        }

        switch (choice) {
            case DARK -> scene.getRoot().getStyleClass().add("dark-mode");
            case null, default -> scene.getRoot().getStyleClass().removeAll("dark-mode");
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
        Platform.runLater(() -> applyVisualTheme(settings.getVisualTheme()));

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
                Platform.runLater(() -> applyVisualTheme(newV));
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
