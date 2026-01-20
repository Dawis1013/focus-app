package main.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import logic.User;
import main.Start;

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
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showError("[RegisterController] Fill out all forms");
            return;
        }

        if (username.length() < 3) {
            showError("[RegisterController] Username must have at least 3 chars");
            return;
        }

        if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")) {
            showError("[RegisterController] Incorrect e-mail format");
            return;
        }

        if (password.length() < 6) {
            showError("[RegisterController] Password must have at least 6 chars");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("[RegisterController] Passwords do not match");
            return;
        }

        User user = new User();

        try {
            if (user.register(username, email, password) != null) {
                Start.showLoginScreen();
            }
        } catch (ExceptionInInitializerError e) {
            System.err.println("[RegisterController] Error connecting to database: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("[RegisterController] Error registering user: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBackToLogin() {
        try {
            Start.showLoginScreen();
        } catch (Exception e) {
            System.out.println("[RegisterController] Error fetching login screen: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}

