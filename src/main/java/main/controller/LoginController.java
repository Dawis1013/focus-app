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
        
        try {
            // Navigate to main screen
            User user = new User();
            if (userExists(user)) {
                Start.showMainScreen();
            } else {
                //show error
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

    //TODO pripojit SQL
    private boolean userExists(User user) {
        //if user in database
            return true;
        //else
            //return false;
    }
}
