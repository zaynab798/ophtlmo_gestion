package com.ophtalmo.controllers;

import com.ophtalmo.database.RendezVousDAO;
import com.ophtalmo.models.Patient;
import com.ophtalmo.models.RendezVous;
import com.ophtalmo.services.AuthService;
import com.ophtalmo.utils.DateUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class PatientInterfaceController {
    
    @FXML private Label userNameLabel;
    @FXML private Label infoLabel;
    @FXML private TableView<RendezVous> rdvTable;
    @FXML private TableColumn<RendezVous, String> colDateRdv;
    @FXML private TableColumn<RendezVous, String> colMotifRdv;
    @FXML private TableColumn<RendezVous, String> colStatutRdv;
    
    private ObservableList<RendezVous> rendezVousList = FXCollections.observableArrayList();
    private RendezVousDAO rendezVousDAO;
    private AuthService authService;
    private Patient currentPatient;
    
    @FXML
    public void initialize() {
        authService = AuthService.getInstance();
        rendezVousDAO = new RendezVousDAO();
        
        currentPatient = authService.getCurrentPatient();
        
        if (currentPatient != null) {
            userNameLabel.setText(currentPatient.getNom() + " " + currentPatient.getPrenom());
            infoLabel.setText("Vous êtes connecté en tant que patient");
        }
        
        configurerTable();
        
        chargerMesRendezVous();
    }
    
    private void configurerTable() {
        colDateRdv.setCellValueFactory(cellData -> {
            LocalDateTime dateHeure = cellData.getValue().getDateHeure();
            return new javafx.beans.property.SimpleStringProperty(DateUtils.formatDateTime(dateHeure));
        });
        
        colMotifRdv.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getMotif()));
        
        colStatutRdv.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatut()));
        
        rdvTable.setItems(rendezVousList);
    }
    
    private void chargerMesRendezVous() {
        try {
            if (currentPatient != null) {
                List<RendezVous> rdvs = rendezVousDAO.getRendezVousByPatient(currentPatient.getId());
                rendezVousList.clear();
                rendezVousList.addAll(rdvs);
                infoLabel.setText("Vous avez " + rdvs.size() + " rendez-vous");
            }
        } catch (SQLException e) {
            afficherErreur("Erreur", "Impossible de charger les rendez-vous: " + e.getMessage());
        }
    }
    
    @FXML
    private void handlePrendreRendezVous() {
        afficherAlerte("Information", "Fonctionnalité à venir : Prendre rendez-vous");
    }
    
    @FXML
    private void handleAnnulerRendezVous() {
        RendezVous selected = rdvTable.getSelectionModel().getSelectedItem();
        if (selected != null && selected.getStatut().equals("PLANIFIE")) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirmation");
            confirm.setHeaderText("Annuler le rendez-vous");
            confirm.setContentText("Voulez-vous vraiment annuler ce rendez-vous ?");
            
            if (confirm.showAndWait().get() == ButtonType.OK) {
                try {
                    String updateSql = "UPDATE rendez_vous SET statut = 'ANNULE' WHERE id = ?";
                    
                    try (java.sql.Connection conn = com.ophtalmo.database.DatabaseConnection.getConnection();
                         java.sql.PreparedStatement stmt = conn.prepareStatement(updateSql)) {
                        
                        stmt.setInt(1, selected.getId());
                        int rows = stmt.executeUpdate();
                        
                        if (rows > 0) {
                            selected.setStatut("ANNULE");
                            rdvTable.refresh();
                            afficherSucces("Succès", "Rendez-vous annulé");
                        } else {
                            afficherErreur("Erreur", "Rendez-vous non trouvé");
                        }
                        
                    } catch (Exception e) {
                        afficherErreur("Erreur", "Impossible d'annuler: " + e.getMessage());
                    }
                    
                } catch (Exception e) {
                    afficherErreur("Erreur", "Impossible d'annuler le rendez-vous: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        } else {
            afficherAlerte("Sélection requise", 
                          "Veuillez sélectionner un rendez-vous planifié à annuler.");
        }
    }
    
    
    
    @FXML
    private void handleLogout() {
        authService.logout();
        retourLogin();
    }
    
    private void retourLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) userNameLabel.getScene().getWindow();
            Scene scene = stage.getScene();
            scene.setRoot(root);

            scene.getStylesheets().clear();
            scene.getStylesheets().add(
                    getClass().getResource("/views/login.css").toExternalForm());
            stage.setTitle("Connexion");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void afficherErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void afficherAlerte(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void afficherSucces(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}