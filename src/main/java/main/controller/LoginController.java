package main.controller;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import logic.User;
import main.Start;
import logic.datahandling.AccountSession;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        
        // Jednoduchá validace - ověřit, že pole nejsou prázdná
        if (email.isEmpty() || password.isEmpty()) {
            System.out.println("Vyplňte prosím všechna pole");
            return;
        }

        // Ověřit formát E-mailu pomocí regulárního výrazu
        if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")) {
            System.out.println("Nesprávný formát E-mailu");
            return;
        }

        User user = new User();
        
        try {
            if (user.login(email, password) != null) {
                Start.showMainScreen();
            } else {
                System.out.println("Nesprávný email nebo heslo");
            }
        } catch (ExceptionInInitializerError e) {
            System.err.println("Chyba při připojení k databázi: " + e.getMessage());
            e.printStackTrace();
            System.out.println("VAROVÁNÍ: Nelze se připojit k databázi. Zkontrolujte připojení.");
        } catch (Exception e) {
            System.out.println("Chyba při přihlášení: " + e.getMessage());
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
            Start.showMainScreen();
        } catch (Exception e) {
            System.out.println("Chyba při přeskočení přihlášení: " + e.getMessage());
            e.printStackTrace();
        }
    }
}