package com.ophtalmo.controllers;

import java.time.LocalDate;

import com.ophtalmo.services.AuthService;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class RegisterController {
    
    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField telephoneField;
    @FXML private DatePicker dateNaissancePicker;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;
    
    private AuthService authService;
    
    @FXML
    public void initialize() {
        authService = AuthService.getInstance();
        dateNaissancePicker.setValue(LocalDate.now().minusYears(18));
        
    }
    
    @FXML
    private void handleRegister() {
        String nom = nomField.getText().trim();
        String prenom = prenomField.getText().trim();
        String telephone = telephoneField.getText().trim();
        LocalDate dateNaissance = dateNaissancePicker.getValue();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        
        
        // Validation
        if (nom.isEmpty() || prenom.isEmpty() || telephone.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showError("Tous les champs sont obligatoires");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showError("Les mots de passe ne correspondent pas");
            return;
        }
        
        if (!email.contains("@")) {
            showError("Email invalide");
            return;
        }
        
        if (!telephone.matches("^[0-9]{8}$")) {
            showError("Téléphone invalide. Doit contenir 8 chiffres ");
            return;
        }
        
        if (authService.telephoneExists(telephone)) {
            showError("Ce numéro de téléphone est déjà utilisé");
            return;
        }
        
        
        if (authService.registerPatient(nom, prenom, telephone, dateNaissance, email, password)) {
            showSuccess("Inscription réussie !");
            retourLogin();
        } else {
            showError("Erreur d'inscription. Email peut-être déjà utilisé.");
        }
    }
    
    @FXML
    private void handleCancel() {
        retourLogin();
    }
    
    private void retourLogin() {
        try {
            Stage stage = (Stage) nomField.getScene().getWindow();
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/views/login.fxml"));
            javafx.scene.Parent root = loader.load();
            stage.setScene(new javafx.scene.Scene(root, 1000, 600));
            Scene scene = stage.getScene();
            scene.setRoot(root);

            scene.getStylesheets().clear();
            scene.getStylesheets().add(
                    getClass().getResource("/views/login.css").toExternalForm());
            stage.setTitle("Connexion");
            stage.setTitle("Connexion");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: red;");
        errorLabel.setVisible(true);
    }
    
    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}