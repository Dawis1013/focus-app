package main.controller;

import jakarta.persistence.NoResultException;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import logic.PasswordService;
import logic.RegisteredUser;
import main.SessionUtil;
import main.Start;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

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
            if (authenticateUser(email, password) != null) {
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

    private RegisteredUser authenticateUser(String email, String pwd) {
        SessionFactory sessionFactory = SessionUtil.getSessionFactory();
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();

            RegisteredUser user;

            try {
                user = session.createQuery("SELECT users FROM users WHERE users.email = :email", RegisteredUser.class)
                        .setParameter("email", email)
                        .getSingleResult();
            } catch (NoResultException e) {
                System.out.println("User does not exist yet");
                return null;
            }

            String storedHash = user.getPasswdHash();

            if (PasswordService.checkPassword(pwd, storedHash)) {
                return user;
            } else {
                System.out.println("Incorrect password");
                return null;
            }
        }
    }
}
