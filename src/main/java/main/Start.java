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
import java.util.prefs.Preferences;

import javafx.stage.StageStyle;
import logic.enums.EnumVisualTheme;
import main.runtime.SysTrayHandler;

public class Start extends Application {

    // Konfigurace cest
    private static final String LOGIN_FXML = "/fxml/Login.fxml";
    private static final String REGISTER_FXML = "/fxml/Register.fxml";
    private static final String FORGOT_PASSWORD_FXML = "/fxml/ForgotPassword.fxml"; // <--- PŘIDÁNO
    private static final String MAIN_LAYOUT_FXML = "/fxml/MainLayout.fxml";
    public static final String TRAY_ICON_PATH = "/icon/tray_icon.png";

    // Standardní rozměry
    private static final double DESIGN_WIDTH = 600;
    private static final double DESIGN_HEIGHT = 1150;
    private static final double STANDARD_DPI = 96.0;

    private static Stage primaryStage;

    // Globální proměnná pro škálovací faktor
    private static double currentScaleFactor = 1.0;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;

        Platform.setImplicitExit(false);

        // --- 1. VÝPOČET DPI ŠKÁLOVÁNÍ ---
        double currentDpi = Screen.getPrimary().getDpi();
        System.out.println("DPI: " + currentDpi);
        currentScaleFactor = STANDARD_DPI / currentDpi;

        final double SCALED_WIDTH = DESIGN_WIDTH * currentScaleFactor;
        final double SCALED_HEIGHT = DESIGN_HEIGHT * currentScaleFactor;

        // 2. Načtení přihlašovací obrazovky
        showLoginScreen(SCALED_WIDTH, SCALED_HEIGHT);

        primaryStage.setTitle("Focus App");
        primaryStage.setResizable(true);
        stage.initStyle(StageStyle.DECORATED);
        stage.initStyle(StageStyle.UNIFIED);

        // --- 3. UMÍSTĚNÍ OKNA ---
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        final double OFFSET = 5 * currentScaleFactor;

        primaryStage.setX(screenBounds.getMaxX() - SCALED_WIDTH - OFFSET);
        primaryStage.setY(screenBounds.getMaxY() - SCALED_HEIGHT - OFFSET);

        // 4. Tray logika
        primaryStage.setOnCloseRequest(e -> {
            e.consume();
            primaryStage.hide();
            SysTrayHandler.minimiseToTray();
        });

        if (SystemTray.isSupported()) {
            SysTrayHandler.createTrayIcon(stage);
        }

        primaryStage.show();
    }

    // --- Metody pro přepínání scén ---

    public static void showLoginScreen(double width, double height) throws Exception {
        Parent root = FXMLLoader.load(Start.class.getResource(LOGIN_FXML));
        Scene scene = new Scene(root, width, height);
        applyTheme(root); // Použití pomocné metody pro téma
        primaryStage.setScene(scene);
    }

    public static void showLoginScreen() throws Exception {
        double width = DESIGN_WIDTH * currentScaleFactor;
        double height = DESIGN_HEIGHT * currentScaleFactor;
        showLoginScreen(width, height);
    }

    public static void showRegisterScreen() throws Exception {
        Parent root = FXMLLoader.load(Start.class.getResource(REGISTER_FXML));
        double width = DESIGN_WIDTH * currentScaleFactor;
        double height = DESIGN_HEIGHT * currentScaleFactor;
        Scene scene = new Scene(root, width, height);
        applyTheme(root);
        primaryStage.setScene(scene);
    }

    // --- NOVÁ METODA PRO ZAPOMENUTÉ HESLO ---
    public static void showForgotPasswordScreen() throws Exception {
        Parent root = FXMLLoader.load(Start.class.getResource(FORGOT_PASSWORD_FXML));

        double width = DESIGN_WIDTH * currentScaleFactor;
        double height = DESIGN_HEIGHT * currentScaleFactor;

        Scene scene = new Scene(root, width, height);
        applyTheme(root); // Aplikujeme tmavý/světlý režim i zde

        primaryStage.setScene(scene);
    }
    // ----------------------------------------

    public static void showMainScreen() throws Exception {
        Parent root = FXMLLoader.load(Start.class.getResource(MAIN_LAYOUT_FXML));
        double width = DESIGN_WIDTH * currentScaleFactor;
        double height = DESIGN_HEIGHT * currentScaleFactor;
        Scene scene = new Scene(root, width, height);
        applyTheme(root);
        primaryStage.setScene(scene);
    }

    /**
     * Pomocná metoda pro aplikaci vzhledu (aby se neopakoval kód)
     */
    private static void applyTheme(Parent root) {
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
            System.out.println("[Start] Nebylo možné aplikovat vzhled: " + e.getMessage());
        }
    }
}