package com.ophtalmo.controllers;

import com.ophtalmo.database.DatabaseConnection;
import com.ophtalmo.database.PatientDAO;
import com.ophtalmo.database.RendezVousDAO;
import com.ophtalmo.models.Patient;
import com.ophtalmo.models.RendezVous;
import com.ophtalmo.utils.DateUtils;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.geometry.Insets;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import com.ophtalmo.services.AuthService;

public class MainController {
    
    
    private ObservableList<Patient> patientsList = FXCollections.observableArrayList();
    private ObservableList<RendezVous> rendezVousList = FXCollections.observableArrayList();
    private PatientDAO patientDAO;
    private RendezVousDAO rendezVousDAO;
    private AuthService authService;
    
    @FXML private Button btnAjouterPatient;
    @FXML private Button btnModifierPatient;
    @FXML private Button btnSupprimerPatient;
    
    @FXML private TableView<Patient> patientsTable;
    @FXML private TableColumn<Patient, String> colNom;
    @FXML private TableColumn<Patient, String> colPrenom;
    @FXML private TableColumn<Patient, String> colTelephone;
    @FXML private TableColumn<Patient, String> colAdresse;
    @FXML private TableColumn<Patient, LocalDate> colDateNaisance;

    @FXML private TextField searchField;
    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;
    @FXML private Button logoutButton;
    
    @FXML private TableView<RendezVous> rdvTable;
    @FXML private TableColumn<RendezVous, String> colPatientRdv;
    @FXML private TableColumn<RendezVous, String> colDateRdv;
    @FXML private TableColumn<RendezVous, String> colMotifRdv;
    @FXML private TableColumn<RendezVous, String> colStatutRdv;
    
    @FXML private DatePicker dateFilter;
    @FXML private ComboBox<String> statutFilter;
    
    @FXML private Label statusLabel;
    
    @FXML
    public void initialize() {
        System.out.println("=INITIALISATION CONTRÔLEUR =");
        
        authService = AuthService.getInstance();
        
        
        userNameLabel.setText(authService.getCurrentUserName());
        userRoleLabel.setText("Rôle: " + authService.getCurrentUserRole());
        
        if (authService.isPatient()) {
            masquerBoutonAjouterPatient();
            
            statusLabel.setText("Bienvenue Patient! Vous ne pouvez pas ajouter d'autres patients.");
        }
        
        try {
            DatabaseConnection.testConnection();
            
            patientDAO = new PatientDAO();
            rendezVousDAO = new RendezVousDAO();
            
            
            
            configurerTablePatients();
            configurerTableRendezVous();
            
            configurerFiltres();
            
            configurerListeners();
            
            mettreAJourStatut();
            
            System.out.println("✅ Initialisation terminée");
            
        } catch (Exception e) {
            System.err.println("❌ Erreur: " + e.getMessage());
            afficherErreur("Erreur", e.getMessage());
        }
    }
    
    private void masquerBoutonAjouterPatient() {
       
        if (btnAjouterPatient != null) {
            btnAjouterPatient.setVisible(false);
            btnAjouterPatient.setManaged(false);
        }
        
        if (btnModifierPatient != null) {
            btnModifierPatient.setVisible(false);
            btnModifierPatient.setManaged(false);
        }
        
        if (btnSupprimerPatient != null) {
            btnSupprimerPatient.setVisible(false);
            btnSupprimerPatient.setManaged(false);
        }
    }
    
    
    private void chargerPatients() throws SQLException {
        patientsList.clear();
        List<Patient> patients = patientDAO.getAllPatients();
        patientsList.addAll(patients);
        patientsTable.setItems(patientsList);  
        System.out.println("📋 Patients chargés: " + patientsList.size());
    }
    
    private void chargerRendezVous() throws SQLException {
        rendezVousList.clear();
        List<RendezVous> rdvs = rendezVousDAO.getAllRendezVous();
        rendezVousList.addAll(rdvs);
        System.out.println("📅 Rendez-vous chargés: " + rendezVousList.size());
    }
    
    private void configurerTablePatients() {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        colDateNaisance.setCellValueFactory(cellData -> 
        new SimpleObjectProperty<>(cellData.getValue().getDateNaissance()));
        
        patientsTable.setItems(patientsList);
        
        patientsTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
    }
    
    private void configurerTableRendezVous() {
        colPatientRdv.setCellValueFactory(cellData -> {
            Patient patient = cellData.getValue().getPatient();
            String nomComplet = (patient != null) ? 
                patient.getNom() + " " + patient.getPrenom() : "Patient inconnu";
            return new javafx.beans.property.SimpleStringProperty(nomComplet);
        });
        
        colDateRdv.setCellValueFactory(cellData -> {
            LocalDateTime dateHeure = cellData.getValue().getDateHeure();
            String formatted = DateUtils.formatDateTime(dateHeure);
            return new javafx.beans.property.SimpleStringProperty(formatted);
        });
        
        colMotifRdv.setCellValueFactory(new PropertyValueFactory<>("motif"));
        colStatutRdv.setCellValueFactory(new PropertyValueFactory<>("statut"));
        
        rdvTable.setItems(rendezVousList);
        
        rdvTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
    }
    
    private void configurerFiltres() {
        ObservableList<String> statuts = FXCollections.observableArrayList(
            "TOUS", "PLANIFIE", "ANNULE", "TERMINE"
        );
        statutFilter.setItems(statuts);
        statutFilter.setValue("TOUS");
        
        dateFilter.setValue(LocalDate.now());
    }
    
    private void configurerListeners() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            try {
                rechercherPatients(newValue);
            } catch (SQLException e) {
                afficherErreur("Erreur de recherche", e.getMessage());
            }
        });
        
        dateFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
            filtrerRendezVous();
        });
        
        // Filtre par statut
        statutFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
            filtrerRendezVous();
        });
    }
    
    private void rechercherPatients(String terme) throws SQLException {
        if (terme == null || terme.trim().isEmpty()) {
            chargerPatients();
        } else {
            patientsList.clear();
            List<Patient> patients = patientDAO.searchPatients(terme);
            patientsList.addAll(patients);
            statusLabel.setText("🔍 " + patients.size() + " patients trouvés");
        }
    }
    
    private void filtrerRendezVous() {
        LocalDate dateFiltre = dateFilter.getValue();
        String statutFiltre = statutFilter.getValue();
        
        List<RendezVous> rdvsFiltres = rendezVousList.stream()
            .filter(rdv -> {
                if (dateFiltre != null) {
                    LocalDate dateRdv = rdv.getDateHeure().toLocalDate();
                    if (!dateRdv.equals(dateFiltre)) {
                        return false;
                    }
                }
                
                if (statutFiltre != null && !statutFiltre.equals("TOUS")) {
                    if (!rdv.getStatut().equals(statutFiltre)) {
                        return false;
                    }
                }
                
                return true;
            })
            .collect(Collectors.toList());
        
        rdvTable.setItems(FXCollections.observableArrayList(rdvsFiltres));
        statusLabel.setText("📅 " + rdvsFiltres.size() + " rendez-vous filtrés");
        
    }
    
    private void mettreAJourStatut() {
        long patientsCount = patientsList.size();
        long rdvAujourdhui = rendezVousList.stream()
            .filter(rdv -> rdv.getDateHeure().toLocalDate().equals(LocalDate.now()))
            .filter(rdv -> rdv.getStatut().equals("PLANIFIE"))
            .count();
        
        Map<String, Long> statsParStatut = rendezVousList.stream()
            .collect(Collectors.groupingBy(
                RendezVous::getStatut,
                Collectors.counting()
            ));
        
        String statutText = String.format(
            " %d patients |  %d RDV aujourd'hui |  Planifiés: %d",
            patientsCount, rdvAujourdhui, statsParStatut.getOrDefault("PLANIFIE", 0L)
        );
        
        statusLabel.setText(statutText);
    }
    
    
   
    
    @FXML
    private void handleModifierPatient() {
        Patient selected = patientsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            System.out.println("Modification du patient: " + selected.getNom());
            afficherFormulairePatient(selected);
        } else {
            afficherAlerte("Sélection requise", "Veuillez sélectionner un patient à modifier.");
        }
    }
    
    @FXML
    private void handleSupprimerPatient() {
        Patient selected = patientsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirmation");
            confirm.setHeaderText("Supprimer le patient");
            confirm.setContentText("Voulez-vous vraiment supprimer " + selected.getNom() + " " + selected.getPrenom() + " ?");
            
            if (confirm.showAndWait().get() == ButtonType.OK) {
                try {
                    patientDAO.deletePatient(selected.getId());
                    patientsList.remove(selected);
                    mettreAJourStatut();
                    afficherSucces("Patient supprimé", "Le patient a été supprimé avec succès.");
                } catch (SQLException e) {
                    afficherErreur("Erreur", "Impossible de supprimer le patient: " + e.getMessage());
                }
            }
        } else {
            afficherAlerte("Sélection requise", "Veuillez sélectionner un patient à supprimer.");
        }
    }
    
    private void afficherFormulairePatient(Patient patient) {
        try {
            Dialog<Patient> dialog = new Dialog<>();
            dialog.setTitle(patient == null ? "Ajouter un patient" : "Modifier un patient");
            
            ButtonType ajouterButton = new ButtonType(patient == null ? "Ajouter" : "Modifier", 
                ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(ajouterButton, ButtonType.CANCEL);
            
            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 150, 10, 10));
            
            TextField nomField = new TextField();
            nomField.setPromptText("Nom");
            TextField prenomField = new TextField();
            prenomField.setPromptText("Prénom");
            TextField telephoneField = new TextField();
            telephoneField.setPromptText("Téléphone");
            TextField adresseField = new TextField();
            adresseField.setPromptText("Adresse");
            DatePicker dateNaissancePicker = new DatePicker();
            
            if (patient != null) {
                nomField.setText(patient.getNom());
                prenomField.setText(patient.getPrenom());
                telephoneField.setText(patient.getTelephone());
                adresseField.setText(patient.getAdresse());
                dateNaissancePicker.setValue(patient.getDateNaissance());
            }
            
            grid.add(new Label("Nom:"), 0, 0);
            grid.add(nomField, 1, 0);
            grid.add(new Label("Prénom:"), 0, 1);
            grid.add(prenomField, 1, 1);
            grid.add(new Label("Téléphone:"), 0, 2);
            grid.add(telephoneField, 1, 2);
            grid.add(new Label("Adresse:"), 0, 3);
            grid.add(adresseField, 1, 3);
            grid.add(new Label("Date de naissance:"), 0, 4);
            grid.add(dateNaissancePicker, 1, 4);
            
            dialog.getDialogPane().setContent(grid);
            
            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == ajouterButton) {
                    Patient nouveauPatient = new Patient();
                    nouveauPatient.setNom(nomField.getText());
                    nouveauPatient.setPrenom(prenomField.getText());
                    nouveauPatient.setTelephone(telephoneField.getText());
                    nouveauPatient.setAdresse(adresseField.getText());
                    nouveauPatient.setDateNaissance(dateNaissancePicker.getValue());
                    
                    if (patient != null) {
                        nouveauPatient.setId(patient.getId());
                    }
                    
                    return nouveauPatient;
                }
                return null;
            });
            
            dialog.showAndWait().ifPresent(result -> {
                try {
                    if (patient == null) {
                        // Ajouter
                        patientDAO.createPatient(result);
                        patientsList.add(result);
                    } else {
                        // Modifier
                        patientDAO.updatePatient(result);
                        patientsTable.refresh();
                    }
                    mettreAJourStatut();
                    afficherSucces("Succès", 
                        patient == null ? "Patient ajouté avec succès." : "Patient modifié avec succès.");
                } catch (SQLException e) {
                    afficherErreur("Erreur", "Impossible de sauvegarder le patient: " + e.getMessage());
                }
            });
            
        } catch (Exception e) {
            afficherErreur("Erreur", "Impossible d'ouvrir le formulaire: " + e.getMessage());
        }
    }
    
    private void afficherDetailsPatient(Patient patient) {
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Détails du patient");
        info.setHeaderText(patient.getNom() + " " + patient.getPrenom());
        
        StringBuilder content = new StringBuilder();
        content.append("Téléphone: ").append(patient.getTelephone()).append("\n");
        if (patient.getAdresse() != null && !patient.getAdresse().isEmpty()) {
            content.append("Adresse: ").append(patient.getAdresse()).append("\n");
        }
        if (patient.getDateNaissance() != null) {
            content.append("Date de naissance: ").append(DateUtils.formatDate(patient.getDateNaissance())).append("\n");
        }
        
        try {
            List<RendezVous> rdvsPatient = rendezVousDAO.getRendezVousByPatient(patient.getId());
            if (!rdvsPatient.isEmpty()) {
                content.append("\nRendez-vous:\n");
                rdvsPatient.stream()
                    .forEach(rdv -> content.append("  • ")
                        .append(DateUtils.formatDateTime(rdv.getDateHeure()))
                        .append(": ").append(rdv.getMotif())
                        .append(" (").append(rdv.getStatut()).append(")\n"));
            }
        } catch (SQLException e) {
            content.append("\n(Impossible de charger les rendez-vous)\n");
        }
        
        info.setContentText(content.toString());
        info.showAndWait();
    }
    
    
    @FXML
    private void handleNouveauRendezVous() {
        Patient selectedPatient = patientsTable.getSelectionModel().getSelectedItem();
        if (selectedPatient != null) {
            afficherFormulaireRendezVous(selectedPatient, null);
        } else {
            afficherAlerte("Sélection requise", "Veuillez sélectionner un patient pour prendre rendez-vous.");
        }
    }
    
    @FXML
    private void handleModifierRendezVous() {
        RendezVous selected = rdvTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            afficherFormulaireRendezVous(selected.getPatient(), selected);
        } else {
            afficherAlerte("Sélection requise", "Veuillez sélectionner un rendez-vous à modifier.");
        }
    }
    
    @FXML
    private void handleAnnulerRendezVous() {
        RendezVous selected = rdvTable.getSelectionModel().getSelectedItem();
        if (selected != null && selected.getStatut().equals("PLANIFIE")) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirmer l'annulation");
            confirm.setHeaderText("Annuler le rendez-vous");
            confirm.setContentText("Voulez-vous vraiment annuler le rendez-vous du " + 
                DateUtils.formatDateTime(selected.getDateHeure()) + " ?");
            
            if (confirm.showAndWait().get() == ButtonType.OK) {
                try {
                    selected.setStatut("ANNULE");
                    rendezVousDAO.updateRendezVous(selected);
                    rdvTable.refresh();
                    mettreAJourStatut();
                    afficherSucces("Rendez-vous annulé", "Le rendez-vous a été annulé avec succès.");
                } catch (SQLException e) {
                    afficherErreur("Erreur", "Impossible d'annuler le rendez-vous: " + e.getMessage());
                }
            }
        } else {
            afficherAlerte("Sélection requise", 
                "Veuillez sélectionner un rendez-vous planifié à annuler.");
        }
    }
    
    @FXML
    private void handleVoirDetailsRendezVous() {
        RendezVous selected = rdvTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            afficherDetailsRendezVous(selected);
        } else {
            afficherAlerte("Sélection requise", "Veuillez sélectionner un rendez-vous.");
        }
    }
    
    private void afficherFormulaireRendezVous(Patient patient, RendezVous rdvExistant) {
        try {
            Dialog<RendezVous> dialog = new Dialog<>();
            dialog.setTitle(rdvExistant == null ? "Nouveau rendez-vous" : "Modifier le rendez-vous");
            
            // Boutons
            ButtonType saveButton = new ButtonType(rdvExistant == null ? "Créer" : "Modifier", 
                ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);
            
            // Formulaire
            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 150, 10, 10));
            
            Label patientLabel = new Label("Patient: " + patient.getNom() + " " + patient.getPrenom());
            TextField motifField = new TextField();
            motifField.setPromptText("Motif de consultation");
            DatePicker datePicker = new DatePicker();
            datePicker.setValue(LocalDate.now());
            
            Spinner<Integer> heureSpinner = new Spinner<>(8, 18, 9);
            heureSpinner.setEditable(true);
            Spinner<Integer> minuteSpinner = new Spinner<>(0, 55, 0, 5);
            minuteSpinner.setEditable(true);
            
            TextArea notesArea = new TextArea();
            notesArea.setPromptText("Notes supplémentaires");
            notesArea.setPrefRowCount(3);
            
            if (rdvExistant != null) {
                motifField.setText(rdvExistant.getMotif());
                datePicker.setValue(rdvExistant.getDateHeure().toLocalDate());
                heureSpinner.getValueFactory().setValue(rdvExistant.getDateHeure().getHour());
                minuteSpinner.getValueFactory().setValue(rdvExistant.getDateHeure().getMinute());
                notesArea.setText(rdvExistant.getNotes());
            }
            
            grid.add(patientLabel, 0, 0, 2, 1);
            grid.add(new Label("Motif:"), 0, 1);
            grid.add(motifField, 1, 1);
            grid.add(new Label("Date:"), 0, 2);
            grid.add(datePicker, 1, 2);
            grid.add(new Label("Heure:"), 0, 3);
            
            HBox heureBox = new HBox(5);
            heureBox.getChildren().addAll(heureSpinner, new Label("h"), minuteSpinner);
            grid.add(heureBox, 1, 3);
            
            grid.add(new Label("Notes:"), 0, 4);
            grid.add(notesArea, 1, 4);
            
            dialog.getDialogPane().setContent(grid);
            
            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButton) {
                    try {
                        LocalDate date = datePicker.getValue();
                        int heure = heureSpinner.getValue();
                        int minute = minuteSpinner.getValue();
                        LocalDateTime dateHeure = LocalDateTime.of(date.getYear(), date.getMonth(), 
                            date.getDayOfMonth(), heure, minute);
                        
                        if (!DateUtils.isFutureDate(dateHeure)) {
                            afficherAlerte("Date invalide", "La date du rendez-vous doit être dans le futur.");
                            return null;
                        }
                        
                        RendezVous rdv = new RendezVous();
                        rdv.setPatient(patient);
                        rdv.setDateHeure(dateHeure);
                        rdv.setMotif(motifField.getText());
                        rdv.setNotes(notesArea.getText());
                        
                        if (rdvExistant != null) {
                            rdv.setId(rdvExistant.getId());
                            rdv.setStatut(rdvExistant.getStatut());
                        }
                        
                        return rdv;
                    } catch (Exception e) {
                        afficherErreur("Erreur", "Date ou heure invalide: " + e.getMessage());
                        return null;
                    }
                }
                return null;
            });
            
            dialog.showAndWait().ifPresent(result -> {
                try {
                    if (rendezVousDAO.hasConflit(result.getDateHeure(), result.getPatient().getId()) && 
                        (rdvExistant == null || !result.getDateHeure().equals(rdvExistant.getDateHeure()))) {
                        afficherAlerte("Conflit", "Ce patient a déjà un rendez-vous à cette date/heure.");
                        return;
                    }
                    
                    if (!rendezVousDAO.isCreneauLibre(result.getDateHeure())) {
                        afficherAlerte("Créneau occupé", "Ce créneau horaire est déjà pris.");
                        return;
                    }
                    
                    if (rdvExistant == null) {
                        rendezVousDAO.createRendezVous(result);
                        rendezVousList.add(result);
                    } else {
                        rendezVousDAO.updateRendezVous(result);
                        rdvTable.refresh();
                    }
                    
                    chargerRendezVous();
                    filtrerRendezVous();
                    
                    afficherSucces("Succès", 
                        rdvExistant == null ? "Rendez-vous créé avec succès." : "Rendez-vous modifié avec succès.");
                    
                } catch (SQLException e) {
                    afficherErreur("Erreur", "Impossible de sauvegarder le rendez-vous: " + e.getMessage());
                }
            });
            
        } catch (Exception e) {
            afficherErreur("Erreur", "Impossible d'ouvrir le formulaire: " + e.getMessage());
        }
    }
    
    private void afficherDetailsRendezVous(RendezVous rdv) {
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Détails du rendez-vous");
        info.setHeaderText("Rendez-vous du " + DateUtils.formatDateTime(rdv.getDateHeure()));
        
        StringBuilder content = new StringBuilder();
        if (rdv.getPatient() != null) {
            content.append("Patient: ").append(rdv.getPatient().getNom())
                   .append(" ").append(rdv.getPatient().getPrenom()).append("\n");
            content.append("Téléphone: ").append(rdv.getPatient().getTelephone()).append("\n");
        }
        
        content.append("Date: ").append(DateUtils.formatDateTime(rdv.getDateHeure())).append("\n");
        content.append("Motif: ").append(rdv.getMotif()).append("\n");
        content.append("Statut: ").append(rdv.getStatut()).append("\n");
        
        if (rdv.getNotes() != null && !rdv.getNotes().isEmpty()) {
            content.append("Notes: ").append(rdv.getNotes()).append("\n");
        }
        
        info.setContentText(content.toString());
        info.showAndWait();
    }
    
    
    
    @FXML
    private void handleFiltrerAujourdhui() {
        dateFilter.setValue(LocalDate.now());
        statutFilter.setValue("PLANIFIE");
    }
    
    // Méthodes utilitaires pour les messages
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
    
    public List<Patient> getPatientsParInitiale(char initiale) {
        return patientsList.stream()
            .filter(p -> p.getNom().charAt(0) == initiale)
            .sorted(Comparator.comparing(Patient::getNom))
            .collect(Collectors.toList());
    }
    
    public Map<String, List<RendezVous>> getRendezVousParMois() {
        return rendezVousList.stream()
            .collect(Collectors.groupingBy(
                rdv -> rdv.getDateHeure().getMonth().toString()
            ));
    }
    
    
    @FXML
    private void handleLogout(ActionEvent event) {
        System.out.println("Logout button clicked");
        
        
		try {
			Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
	        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/login.fxml"));
	        Parent root;
			root = loader.load();
			Scene scene = new Scene(root, 1000, 600);
		    stage.setScene(scene);
            scene.setRoot(root);

            scene.getStylesheets().clear();
            scene.getStylesheets().add(
                    getClass().getResource("/views/login.css").toExternalForm());
            stage.setTitle("Connexion");
		} catch (IOException e) {
			e.printStackTrace();
		}
        
        
       
    }
}