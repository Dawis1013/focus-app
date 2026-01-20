package main.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DialogPane;
import javafx.scene.control.TextField;
import main.Start;

public class ForgotPasswordController {

    @FXML
    private TextField emailField;

    @FXML
    private void handleReset() {
        String email = emailField.getText().trim();

        if (email.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Chyba", "Prosím zadejte email.");
            return;
        }

        System.out.println("Odesílám instrukce na: " + email);

        showAlert(Alert.AlertType.INFORMATION, "Hotovo", "Instrukce pro obnovu hesla byly odeslány na váš email.");
        try {
            Start.showLoginScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() {
        try {
            Start.showLoginScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);

        DialogPane dialogPane = alert.getDialogPane();
        try {
            dialogPane.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            dialogPane.getStyleClass().add("my-dialog");
        } catch (Exception e) {
        }

        alert.showAndWait();
    }
}