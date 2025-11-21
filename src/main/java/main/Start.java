package main;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Start extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;

        // Load login screen initially
        showLoginScreen();

        primaryStage.setTitle("Focus App");
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void showLoginScreen() throws Exception {
        Parent root = FXMLLoader.load(
                Start.class.getResource("/fxml/Login.fxml")
        );
        Scene scene = new Scene(root, 440, 956);
        primaryStage.setScene(scene);
    }

    public static void showMainScreen() throws Exception {
        Parent root = FXMLLoader.load(
                Start.class.getResource("/fxml/MainLayout.fxml")
        );
        Scene scene = new Scene(root, 440, 956);
        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
