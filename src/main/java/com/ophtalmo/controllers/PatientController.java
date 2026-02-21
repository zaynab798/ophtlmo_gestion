package com.ophtalmo.controllers;

import com.ophtalmo.database.PatientDAO;
import com.ophtalmo.models.Patient;
import com.ophtalmo.utils.Validator;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.SQLException;
import java.time.LocalDate;

public class PatientController {
    
    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField telephoneField;
    @FXML private TextField adresseField;
    @FXML private DatePicker dateNaissancePicker;
    
    @FXML private Label titleLabel;
    @FXML private Button saveButton;
    
    private Patient patient;
    private PatientDAO patientDAO;
    private boolean saved;
    
    @FXML
    public void initialize() {
        patientDAO = new PatientDAO();
        saved = false;
    }
    
    public void setPatient(Patient patient) {
        this.patient = patient;
        if (patient != null) {
            titleLabel.setText("Modifier le Patient");
            saveButton.setText("Modifier");
            
            nomField.setText(patient.getNom());
            prenomField.setText(patient.getPrenom());
            telephoneField.setText(patient.getTelephone());
            adresseField.setText(patient.getAdresse());
            if (patient.getDateNaissance() != null) {
                dateNaissancePicker.setValue(patient.getDateNaissance());
            }
        } else {
            titleLabel.setText("Nouveau Patient");
            saveButton.setText("Ajouter");
        }
    }
    
    public Patient getPatient() {
        return patient;
    }
    
    public boolean isSaved() {
        return saved;
    }
    
    @FXML
    private void handleSave() {
        try {
            String nom = nomField.getText().trim();
            String prenom = prenomField.getText().trim();
            String telephone = telephoneField.getText().trim();
            String adresse = adresseField.getText().trim();
            LocalDate dateNaissance = dateNaissancePicker.getValue();
            
            Validator.ValidationResult validation = Validator.validatePatient(
                nom, prenom, telephone, adresse, dateNaissance);
            
            if (!validation.isValid()) {
                showAlert(Alert.AlertType.ERROR, "Erreur de validation", 
                    "Veuillez corriger les erreurs suivantes:", validation.getErrorMessage());
                return;
            }
            
            if (patient == null) {
                patient = new Patient(nom, prenom, telephone);
            } else {
                patient.setNom(nom);
                patient.setPrenom(prenom);
                patient.setTelephone(telephone);
            }
            
            patient.setAdresse(adresse.isEmpty() ? null : adresse);
            patient.setDateNaissance(dateNaissance);
            
            if (patient.getId() == 0) {
                patientDAO.createPatient(patient);
            } else {
                patientDAO.updatePatient(patient);
            }
            
            saved = true;
            closeWindow();
            
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur de base de données", 
                "Impossible de sauvegarder le patient:", e.getMessage());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", 
                "Une erreur est survenue:", e.getMessage());
        }
    }
    
    @FXML
    private void handleCancel() {
        saved = false;
        closeWindow();
    }
    
    private void closeWindow() {
        Stage stage = (Stage) nomField.getScene().getWindow();
        stage.close();
    }
    
    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}