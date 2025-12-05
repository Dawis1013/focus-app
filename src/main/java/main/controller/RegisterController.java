package main.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import logic.PasswordUtil;
import logic.User;
import main.runtime.UserRepository;
import logic.RegisteredUser;
import main.Start;
import main.runtime.DatabaseSession;

public class RegisterController {

    @FXML
    private TextField usernameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void handleRegister() {
        // Skrýt předchozí chybovou zprávu
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Validace - kontrola prázdných polí
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showError("Vyplňte prosím všechna pole");
            return;
        }

        // Validace - kontrola délky uživatelského jména
        if (username.length() < 3) {
            showError("Uživatelské jméno musí mít alespoň 3 znaky");
            return;
        }

        // Validace - kontrola formátu e-mailu
        if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")) {
            showError("Nesprávný formát e-mailu");
            return;
        }

        // Validace - kontrola délky hesla
        if (password.length() < 6) {
            showError("Heslo musí mít alespoň 6 znaků");
            return;
        }

        // Validace - kontrola shody hesel
        if (!password.equals(confirmPassword)) {
            showError("Hesla se neshodují");
            return;
        }

        User user = new User();

        try {
            if (user.register(username, email, password) != null) {
                Start.showLoginScreen();
            }
        } catch (ExceptionInInitializerError e) {
            System.err.println("Chyba při připojení k databázi: " + e.getMessage());
            e.printStackTrace();
            System.out.println("VAROVÁNÍ: Nelze se připojit k databázi. Zkontrolujte připojení.");
        } catch (Exception e) {
            System.out.println("Chyba při registrace: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBackToLogin() {
        // Přechod zpět na přihlašovací obrazovku
        try {
            Start.showLoginScreen();
        } catch (Exception e) {
            System.out.println("Chyba při přechodu na přihlášení: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Pomocná metoda pro zobrazení chybové zprávy
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}

