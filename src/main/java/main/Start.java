package main;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Screen;
import javafx.geometry.Rectangle2D;

import java.awt.*;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.io.InputStream;
import java.util.prefs.Preferences;

import javafx.stage.StageStyle;
import logic.enums.EnumVisualTheme;

public class Start extends Application {

    // Konfigurace cest a standardních rozměrů (pro design na 96 DPI)
    private static final String LOGIN_FXML = "/fxml/Login.fxml";
    private static final String MAIN_LAYOUT_FXML = "/fxml/MainLayout.fxml";
    private static final String TRAY_ICON_PATH = "/icon/tray_icon.png";

    // Standardní rozměry, které se budou škálovat
    private static final double DESIGN_WIDTH = 540; // Optimalizovaná šířka
    private static final double DESIGN_HEIGHT = 1150; // Optimalizovaná výška
    private static final double STANDARD_DPI = 96.0;

    //TODO: opravit škálování

    private static Stage primaryStage;
    private static TrayIcon trayIcon;

    // Globální proměnná pro škálovací faktor
    private static double currentScaleFactor = 1.0;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;

        // Vypne implicitní ukončení JVM po zavření okna (nutné pro System Tray)
        Platform.setImplicitExit(false);

        // --- 1. VÝPOČET DPI ŠKÁLOVÁNÍ ---

        // Vypočítá faktor pro konzistentní fyzickou velikost UI
        double currentDpi = Screen.getPrimary().getDpi();
        System.out.println("DPI: " + currentDpi);
        currentScaleFactor = STANDARD_DPI / currentDpi;

        // Vypočteme skutečné (škálované) rozměry okna
        final double SCALED_WIDTH = DESIGN_WIDTH * currentScaleFactor;
        final double SCALED_HEIGHT = DESIGN_HEIGHT * currentScaleFactor;


        // 2. Načtení přihlašovací obrazovky
        showLoginScreen(SCALED_WIDTH, SCALED_HEIGHT);

        primaryStage.setTitle("Focus App");
        primaryStage.setResizable(true);
        stage.initStyle(StageStyle.DECORATED);
        stage.initStyle(StageStyle.UNIFIED);


        // --- 3. UMÍSTĚNÍ OKNA PŘESNĚ NAD LIŠTOU (PRAVÝ DOLNÍ ROH) ---

        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        final double OFFSET = 5 * currentScaleFactor; // Odsazení, které se škáluje

        // X-pozice: Pravý okraj minus SCALED_WIDTH minus odsazení
        primaryStage.setX(screenBounds.getMaxX() - SCALED_WIDTH - OFFSET);

        // Y-pozice: Spodní okraj vizuální plochy minus SCALED_HEIGHT minus odsazení
        primaryStage.setY(screenBounds.getMaxY() - SCALED_HEIGHT - OFFSET);

        // -------------------------------------------------------------

        // 4. Nastavení minimalizace do traye při zavření okna (X)
        primaryStage.setOnCloseRequest(e -> {
            e.consume(); // Zabrání výchozímu ukončení
            primaryStage.hide();

            if (trayIcon != null) {
                trayIcon.displayMessage(
                        "Focus App běží na pozadí",
                        "Pro obnovení klikněte na ikonu v liště.",
                        TrayIcon.MessageType.INFO
                );
            }
        });

        // 5. Inicializace System Tray
        if (SystemTray.isSupported()) {
            createTrayIcon(stage);
        }

        primaryStage.show();
    }

    /** Vytvoří ikonu a menu v systémové liště (System Tray). */
    private void createTrayIcon(final Stage stage) {
        try {
            InputStream iconStream = Start.class.getResourceAsStream(TRAY_ICON_PATH);

            if (iconStream == null) {
                System.err.println("Chyba: Ikona pro System Tray nebyla nalezena na cestě: " + TRAY_ICON_PATH);
                return;
            }

            java.awt.Image image = ImageIO.read(iconStream);

            PopupMenu popup = new PopupMenu();

            MenuItem openItem = new MenuItem("Otevřít Focus App");
            openItem.addActionListener(e -> Platform.runLater(stage::show));
            popup.add(openItem);

            MenuItem exitItem = new MenuItem("Ukončit");
            exitItem.addActionListener(e -> {
                SystemTray.getSystemTray().remove(trayIcon);
                Platform.exit();
                System.exit(0);
            });
            popup.add(exitItem);

            trayIcon = new TrayIcon(image, "FocusApp Pomodoro (spuštěno)", popup);
            trayIcon.setImageAutoSize(true);
            trayIcon.addActionListener(e -> Platform.runLater(stage::show));

            SystemTray.getSystemTray().add(trayIcon);

        } catch (AWTException | IOException e) {
            System.err.println("Chyba při inicializaci System Tray: " + e.getMessage());
        }
    }

    /** Statická metoda pro bezpečnou aktualizaci popisku TrayIconu. */
    public static void updateTrayTooltip(String timeRemaining) {
        if (trayIcon != null) {
            // Aktualizace AWT komponent musí proběhnout v AWT vlákně
            java.awt.EventQueue.invokeLater(() -> {
                trayIcon.setToolTip("FocusApp – Zbývá: " + timeRemaining);
            });
        }
    }

    // --- Metody pro přepínání scén ---

    public static void showLoginScreen(double width, double height) throws Exception {
        Parent root = FXMLLoader.load(
                Start.class.getResource(LOGIN_FXML)
        );
        // Používáme škálované rozměry
        Scene scene = new Scene(root, width, height);

        try {
            Preferences prefs = Preferences.userNodeForPackage(main.controller.SettingsController.class);
            String themeName = prefs.get("visual.theme", logic.enums.EnumVisualTheme.SYSTEM.name());
            logic.enums.EnumVisualTheme theme = logic.enums.EnumVisualTheme.valueOf(themeName);
            if (theme == logic.enums.EnumVisualTheme.DARK) {
                if (!root.getStyleClass().contains("dark-mode")) root.getStyleClass().add("dark-mode");
            } else {
                root.getStyleClass().removeAll("dark-mode");
            }
        } catch (Exception e) {
            System.out.println("[Start] Nebylo možné nastavit uložený vzhled při loginu: " + e.getMessage());
        }

        primaryStage.setScene(scene);
    }

    public static void showMainScreen() throws Exception {
        Parent root = FXMLLoader.load(
                Start.class.getResource(MAIN_LAYOUT_FXML)
        );
        // Používáme škálované rozměry pro konzistentní velikost
        double width = DESIGN_WIDTH * currentScaleFactor;
        double height = DESIGN_HEIGHT * currentScaleFactor;

        Scene scene = new Scene(root, width, height);

        try {
            Preferences prefs = Preferences.userNodeForPackage(main.controller.SettingsController.class);
            String themeName = prefs.get("visual.theme", EnumVisualTheme.SYSTEM.name());
            EnumVisualTheme theme = EnumVisualTheme.valueOf(themeName);
            if (theme == EnumVisualTheme.DARK) {
                if (!root.getStyleClass().contains("dark-mode")) root.getStyleClass().add("dark-mode");
            } else {
                root.getStyleClass().removeAll("dark-mode");
            }
         } catch (Exception e) {
             System.out.println("[Start] Nebylo možné aplikovat uložený vzhled: " + e.getMessage());
         }

         primaryStage.setScene(scene);
    }

    // --- Statický Getter ---
    public static TrayIcon getTrayIcon() {
        return trayIcon;
    }
}