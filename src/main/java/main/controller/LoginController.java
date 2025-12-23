package main.controller;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import logic.User;
import main.Start;
import main.runtime.AccountSession;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    @FXML
    private void handleLogin() {
        System.out.println("Přihlášení úspěšné.");
        try {
            Start.showMainScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRegister() {
        try {
            Start.showRegisterScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSkipLogin() {
        try {
            System.out.println("Guest mód aktivován.");
            User guestUser = new User();
            AccountSession.setCurrentUser(guestUser);
            Start.showMainScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleForgotPassword() {
        try {
            // PŘEPNUTÍ NA NOVOU SCÉNU
            Start.showForgotPasswordScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}