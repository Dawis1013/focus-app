package main;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos; // Důležitý import pro zarovnání
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane; // Vracíme se ke StackPane
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import javafx.stage.Screen;
import javafx.geometry.Rectangle2D;
import javafx.stage.StageStyle;
import logic.User;
import logic.datahandling.AccountSession;
import logic.enums.VisualTheme;
import logic.SysTrayHandler;

import java.awt.*;

public class Start extends Application {

    // Konfigurace cest
    private static final String LOGIN_FXML = "/fxml/Login.fxml";
    private static final String REGISTER_FXML = "/fxml/Register.fxml";
    private static final String FORGOT_PASSWORD_FXML = "/fxml/ForgotPassword.fxml";
    private static final String MAIN_LAYOUT_FXML = "/fxml/MainLayout.fxml";

    public static final String TRAY_ICON_PATH = "/icon/tray_icon.png";

    private static Stage primaryStage;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        Platform.setImplicitExit(false);

        // Startujeme Loginem
        showLoginScreen();

        primaryStage.setTitle("Focus App");
        primaryStage.setResizable(false);
        stage.initStyle(StageStyle.DECORATED);

        // Tray logika
        primaryStage.setOnCloseRequest(e -> {
            e.consume();
            primaryStage.hide();
            SysTrayHandler.minimiseToTray();
        });

        if (SystemTray.isSupported()) {
            SysTrayHandler.createTrayIcon(stage);
        }

        primaryStage.show();
        positionWindow();
    }

    // --- KONFIGURACE VELIKOSTÍ ---

    public static void showLoginScreen() throws Exception {
        showScreen(LOGIN_FXML, 450, 800, 0.75);
    }

    public static void showRegisterScreen() throws Exception {
        showScreen(REGISTER_FXML, 450, 800, 0.75);
    }

    public static void showForgotPasswordScreen() throws Exception {
        showScreen(FORGOT_PASSWORD_FXML, 450, 800, 0.75);
    }

    public static void showMainScreen() throws Exception {
        // Tvoje nastavení: 480x900, 75% výšky
        showScreen(MAIN_LAYOUT_FXML, 480, 900, 0.75);
    }

    // --- UNIVERZÁLNÍ NAČÍTAČ ---

    private static void showScreen(String fxmlPath, double virtW, double virtH, double screenRatio) throws Exception {
        FXMLLoader loader = new FXMLLoader(Start.class.getResource(fxmlPath));
        Parent root = loader.load();

        // 1. Vnutíme layoutu virtuální velikost
        if (root instanceof Region) {
            ((Region) root).setPrefSize(virtW, virtH);
            ((Region) root).setMinSize(virtW, virtH);
            ((Region) root).setMaxSize(virtW, virtH);
        }

        // 2. Výpočet škálování
        double screenHeight = Screen.getPrimary().getVisualBounds().getHeight();
        double targetWindowHeight = screenHeight * screenRatio;
        double scaleFactor = targetWindowHeight / virtH;
        double targetWindowWidth = virtW * scaleFactor;

        // 3. Aplikace zoomu
        root.getTransforms().setAll(new Scale(scaleFactor, scaleFactor));

        // --- FINÁLNÍ OPRAVA ---
        // 1. Použijeme StackPane (aby fungovalo Dark Mode pozadí přes celé okno).
        StackPane wrapper = new StackPane(root);

        // 2. DŮLEŽITÉ: Zarovnáme obsah vlevo nahoře.
        // Tím zabráníme tomu, aby StackPane centroval zmenšený obsah doprostřed (což dělalo ten posun).
        wrapper.setAlignment(Pos.TOP_LEFT);

        // 3. Aplikujeme barvy na wrapper
        loadVisuals(wrapper);

        Scene scene = new Scene(wrapper, targetWindowWidth, targetWindowHeight);

        primaryStage.setScene(scene);

        if (primaryStage.isShowing()) {
            positionWindow();
        }
    }

    private static void positionWindow() {
        Platform.runLater(() -> {
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

            // Zarovnání doprava s odstupem 5px
            primaryStage.setX(screenBounds.getMaxX() - primaryStage.getWidth() - 5);
            primaryStage.setY(screenBounds.getMaxY() - primaryStage.getHeight());
        });
    }

    private static void loadVisuals(Parent root) {
        AccountSession.getCurrentUser(User.class).ifPresent(user -> {
            if (user.getSettings() != null) {
                VisualTheme theme = user.getSettings().getVisualTheme();
                switch (theme) {
                    case DARK -> root.getStyleClass().add("dark-mode");
                    default -> root.getStyleClass().removeAll("dark-mode");
                }
            }
        });
    }
}