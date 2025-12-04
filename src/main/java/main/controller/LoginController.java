package main.controller;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import logic.User;
import main.Start;

public class LoginController {
    
    @FXML
    private TextField emailField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private void handleLogin() {
        String email = emailField.getText();
        String password = passwordField.getText();
        
        // Simple validation
        if (email.isEmpty() || password.isEmpty()) {
            System.out.println("Please fill in all fields");
            return;
        }

        //email regex check
        if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")) {
            System.out.println("Incorrect email format");
            return;
        }

        User user = new User();
        
        try {
            // Navigate to main screen
            if (user.login(email, password) != null) {
                Start.showMainScreen();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleForgotPassword() {
        System.out.println("Forgot password clicked");
    }
    
    @FXML
    private void handleRegister() {
        System.out.println("Register clicked");
    }
    
    @FXML
    private void handleSkipLogin() {
        try {
            Start.showMainScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
