package main.controller;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import logic.User;
import logic.datahandling.AccountSession;
import main.Start;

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
                // VOLÁME CENTRÁLNÍ METODU ZE STARTU
                Start.showMainScreen();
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
            // VOLÁME CENTRÁLNÍ METODU ZE STARTU
            Start.showMainScreen();
        } catch (Exception e) {
            System.out.println("Chyba při přeskočení přihlášení: " + e.getMessage());
            e.printStackTrace();
        }
    }
}