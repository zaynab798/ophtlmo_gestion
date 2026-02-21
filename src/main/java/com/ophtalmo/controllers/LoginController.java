package com.ophtalmo.controllers;

import com.ophtalmo.services.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LoginController {
    
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;
   
    
    private AuthService authService;
    
    @FXML
    public void initialize() {
        authService = AuthService.getInstance();
       
        
        passwordField.setOnAction(e -> handleLogin());
        emailField.setOnAction(e -> handleLogin());
    }
    
    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();
        
        if (email.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }
        
        if (authService.login(email, password)) {
        	 if (authService.isPatient()) {
                 loadPatientInterface();
             } else {
                 loadAdminInterface();
             }
        } else {
            showError("Email ou mot de passe incorrect");
            passwordField.clear();
        }
    }
    
    
    private void loadPatientInterface() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/patient_interface.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) loginButton.getScene().getWindow();

            Scene scene = new Scene(root, 1000, 600);

            scene.getStylesheets().add(
                    getClass().getResource("/views/patient.css").toExternalForm()
            );

            stage.setScene(scene);
            stage.setTitle("Espace Patient - " + authService.getCurrentUserName());
            stage.centerOnScreen();

        } catch (Exception e) {
            showError("Erreur chargement interface patient");
            e.printStackTrace();
        }
    }

    
    private void loadAdminInterface() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/main.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1000, 600));
            stage.setTitle("Cabinet d'Ophtalmologie - " + authService.getCurrentUserName());
            stage.centerOnScreen();
            
        } catch (Exception e) {
            showError("Erreur chargement interface admin: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    
    
    @FXML
    private void handleRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/register.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1000, 600));
            stage.setTitle("Inscription Patient");
            
        } catch (Exception e) {
            showError("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleExit() {
        Stage stage = (Stage) loginButton.getScene().getWindow();
        stage.close();
    }
    
    private void loadMainInterface() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/main.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) loginButton.getScene().getWindow();
            Scene scene = new Scene(root, 1000, 600);
            stage.setScene(scene);
            stage.setTitle("Cabinet d'Ophtalmologie - " + authService.getCurrentUserName());
            stage.centerOnScreen();
            
        } catch (Exception e) {
            showError("Erreur de chargement: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}