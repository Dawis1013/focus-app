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

import javafx.stage.StageStyle;
import logic.User;
import logic.datahandling.AccountSession;
import logic.enums.VisualTheme;
import logic.SysTrayHandler;

public class Start extends Application {

    // Konfigurace cest
    private static final String LOGIN_FXML = "/fxml/Login.fxml";
    private static final String REGISTER_FXML = "/fxml/Register.fxml";
    private static final String FORGOT_PASSWORD_FXML = "/fxml/ForgotPassword.fxml"; // <--- PŘIDÁNO
    private static final String MAIN_LAYOUT_FXML = "/fxml/MainLayout.fxml";
    public static final String TRAY_ICON_PATH = "/icon/tray_icon.png";

    // Standardní rozměry
    private static final double DESIGN_WIDTH = 650;
    private static final double DESIGN_HEIGHT = 1150;
    private static final double STANDARD_DPI = 96.0;

    //TODO: opravit škálování

    private static Stage primaryStage;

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

        // --- 3. UMÍSTĚNÍ OKNA ---
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        final double OFFSET = 5 * currentScaleFactor; // Odsazení, které se škáluje

        // X-pozice: Pravý okraj minus SCALED_WIDTH minus odsazení
        primaryStage.setX(screenBounds.getMaxX() - SCALED_WIDTH - OFFSET);

        // Y-pozice: Spodní okraj vizuální plochy minus SCALED_HEIGHT minus odsazení
        primaryStage.setY(screenBounds.getMaxY() - SCALED_HEIGHT - OFFSET);

        // 4. Tray logika
        primaryStage.setOnCloseRequest(e -> {
            e.consume(); // Zabrání výchozímu ukončení
            primaryStage.hide();

            SysTrayHandler.minimiseToTray();
        });

        // 5. Inicializace System Tray
        if (SystemTray.isSupported()) {
            SysTrayHandler.createTrayIcon(stage);
        }

        primaryStage.show();
    }

    // --- Metody pro přepínání scén ---

    public static void showLoginScreen(double width, double height) throws Exception {
        Parent root = FXMLLoader.load(
                Start.class.getResource(LOGIN_FXML)
        );
        // Používáme škálované rozměry
        Scene scene = new Scene(root, width, height);

        loadVisuals(root);

        primaryStage.setScene(scene);
    }

    public static void showLoginScreen() throws Exception {
        double width = DESIGN_WIDTH * currentScaleFactor;
        double height = DESIGN_HEIGHT * currentScaleFactor;
        showLoginScreen(width, height);
    }

    public static void showRegisterScreen() throws Exception {
        Parent root = FXMLLoader.load(
                Start.class.getResource(REGISTER_FXML)
        );
        double width = DESIGN_WIDTH * currentScaleFactor;
        double height = DESIGN_HEIGHT * currentScaleFactor;

        Scene scene = new Scene(root, width, height);

        loadVisuals(root);

        primaryStage.setScene(scene);
    }

    public static void showForgotPasswordScreen() throws Exception {
        Parent root = FXMLLoader.load(
                Start.class.getResource(FORGOT_PASSWORD_FXML)
        );
        double width = DESIGN_WIDTH * currentScaleFactor;
        double height = DESIGN_HEIGHT * currentScaleFactor;

        Scene scene = new Scene(root, width, height);

        loadVisuals(root);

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

        loadVisuals(root);

         primaryStage.setScene(scene);
    }

    private static void loadVisuals(Parent root) {
        AccountSession.getCurrentUser(User.class).ifPresent(user -> {
            if (user.getSettings() != null) {
                VisualTheme theme = user.getSettings().getVisualTheme();

                //Add more themes if necessary
                switch (theme) {
                    case DARK -> root.getStyleClass().add("dark-mode");
                    case LIGHT -> {}
                    case SYSTEM -> {}
                    case DRACULA -> {}
                    default -> root.getStyleClass().removeAll("dark-mode");
                }
            }
        });
    }
}