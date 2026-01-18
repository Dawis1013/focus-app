package main.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Screen;
import javafx.stage.Stage;
import logic.User;
import logic.datahandling.AccountSession;
import main.Start;

import java.io.IOException;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            System.out.println("Vyplňte prosím všechna pole");
            return;
        }

        if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")) {
            System.out.println("Nesprávný formát E-mailu");
            return;
        }

        User user = new User();
        try {
            if (user.login(email, password) != null) {
                loadMainApp(); // Otevření hlavní aplikace
            } else {
                System.out.println("Nesprávný email nebo heslo");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleForgotPassword() {
        try {
            Start.showForgotPasswordScreen();
        } catch (Exception e) {
            System.out.println("Chyba při přechodu na obnovu hesla: " + e.getMessage());
        }
    }

    @FXML
    private void handleRegister() {
        try {
            Start.showRegisterScreen();
        } catch (Exception e) {
            System.out.println("Chyba při přechodu na registraci: " + e.getMessage());
        }
    }

    @FXML
    private void handleSkipLogin() {
        try {
            User user = new User();
            AccountSession.setCurrentUser(user);
            loadMainApp(); // Otevření hlavní aplikace
        } catch (Exception e) {
            System.out.println("Chyba při přeskočení přihlášení: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // --- FINÁLNÍ METODA PRO POZICOVÁNÍ (Action Center Style) ---
    private void loadMainApp() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainLayout.fxml"));
            Parent root = loader.load();

            // Získání aktuálního okna (Stage)
            // Používáme emailField pro získání reference na okno
            Stage stage = (Stage) emailField.getScene().getWindow();

            Scene scene = new Scene(root);
            stage.setScene(scene);

            // 1. Zjistíme "čistou" velikost obrazovky (bez spodní lišty)
            Rectangle2D bounds = Screen.getPrimary().getVisualBounds();

            // 2. ŠÍŘKA: 560px
            double targetWidth = 560;
            stage.setWidth(targetWidth);

            // 3. VÝŠKA
            double targetHeight = bounds.getHeight() * 0.8;
            stage.setHeight(targetHeight);

            // 4. POZICE X: Přilepit DOPRAVA
            // (Pravý okraj obrazovky - šířka okna)
            stage.setX(bounds.getMaxX() - targetWidth);

            // 5. POZICE Y: Přilepit DOLŮ k liště
            // (Spodek dostupné plochy - výška okna)
            // Tím zajistíme, že spodek okna bude sedět přesně na liště.
            stage.setY(bounds.getMaxY() - targetHeight);

            stage.show();

        } catch (IOException e) {
            System.err.println("Chyba při načítání hlavní aplikace: " + e.getMessage());
            e.printStackTrace();
        }
    }
}