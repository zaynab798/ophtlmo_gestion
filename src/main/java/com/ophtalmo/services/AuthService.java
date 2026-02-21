package com.ophtalmo.services;

import com.ophtalmo.database.PatientDAO;
import com.ophtalmo.database.UtilisateurDAO;
import com.ophtalmo.models.Patient;
import com.ophtalmo.models.Utilisateur;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

public class AuthService {
    
    private static AuthService instance;
    private UtilisateurDAO utilisateurDAO;
    private PatientDAO patientDAO;
    private Utilisateur currentUser;
    private Patient currentPatient;
    
    private AuthService() {
        this.utilisateurDAO = new UtilisateurDAO();
        this.patientDAO = new PatientDAO();
    }
    
    public static AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }
    
    public boolean login(String email, String password) {
        try {
            System.out.println("🔍 Tentative de connexion pour: " + email);
            
            Optional<Patient> patientOpt = patientDAO.authenticatePatient(email, password);
            if (patientOpt.isPresent()) {
                currentPatient = patientOpt.get();
                currentUser = null;
                System.out.println("✅ Patient connecté: " + currentPatient.getNom() + " " + currentPatient.getPrenom());
                return true;
            }
            
            Optional<Utilisateur> userOpt = utilisateurDAO.authenticate(email, password);
            if (userOpt.isPresent()) {
                currentUser = userOpt.get();
                currentPatient = null;
                System.out.println("Utilisateur connecté: " + currentUser.getNomComplet() + 
                                 " - Rôle: " + currentUser.getRole().getLibelle());
                return true;
            }
            
            System.out.println(" Échec de connexion pour: " + email);
            return false;
            
        } catch (SQLException e) {
            System.err.println("Erreur d'authentification: " + e.getMessage());
            return false;
        }
    }
    
    public void logout() {
        System.out.println("Déconnexion: " + getCurrentUserName());
        currentUser = null;
        currentPatient = null;
    }
    
    public boolean isLoggedIn() {
        return currentUser != null || currentPatient != null;
    }
    
    public boolean isPatient() {
        return currentPatient != null;
    }
    
    public boolean isStaff() {
        return currentUser != null && currentUser.isStaff();
    }
    
    public boolean isAdmin() {
        return currentUser != null && 
               (currentUser.isMedecin() || currentUser.isSecretaire());
    }
    
    public boolean isMedecin() {
        return currentUser != null && currentUser.isMedecin();
    }
    
    public boolean isSecretaire() {
        return currentUser != null && currentUser.isSecretaire();
    }
    
    // Permissions
    public boolean canManagePatients() {
        return isStaff(); 
    }
    
    public boolean canManageAppointments() {
        return isStaff(); 
    }
    
    public boolean canViewMedicalRecords() {
        return isMedecin() || isPatient();
    }
    
    public boolean canManageMedicalRecords() {
        return isMedecin(); 
    }
    
    public boolean canAddPatient() {
        return false; 
    }
    
    public String getCurrentUserName() {
        if (isPatient()) {
            return currentPatient.getNom() + " " + currentPatient.getPrenom();
        } else if (currentUser != null) {
            return currentUser.getNomComplet();
        }
        return "Non connecté";
    }
    
    public String getCurrentUserRole() {
        if (isPatient()) {
            return "Patient";
        } else if (currentUser != null) {
            return currentUser.getRole().getLibelle();
        }
        return "Aucun";
    }
    
    public String getCurrentUserEmail() {
        if (isPatient()) {
            return currentPatient.getEmail();
        } else if (currentUser != null) {
            return currentUser.getEmail();
        }
        return "";
    }
    
    // Getters
    public Utilisateur getCurrentUser() {
        return currentUser;
    }
    
    public Patient getCurrentPatient() {
        return currentPatient;
    }
    
   
    public boolean registerPatient(String nom, String prenom, String telephone, 
                                   LocalDate dateNaissance, String email, String password) {
        try {
            if (patientDAO.emailExists(email)) {
                System.err.println("❌ Email existe déjà: " + email);
                return false;
            }
            
            if (patientDAO.telephoneExists(telephone)) {
                System.err.println("❌ Téléphone existe déjà: " + telephone);
                return false;
            }
            
            Patient patient = new Patient();
            patient.setNom(nom);
            patient.setPrenom(prenom);
            patient.setTelephone(telephone);
            patient.setDateNaissance(dateNaissance); // AJOUTÉ
            patient.setEmail(email);
            patient.setPassword(password);
            
            patientDAO.createPatient(patient);
            
            System.out.println("✅ Patient enregistré: " + nom + " " + prenom + 
                              " (" + email + ") - Naissance: " + dateNaissance);
            return true;
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur enregistrement: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean telephoneExists(String telephone) {
        try {
            return patientDAO.telephoneExists(telephone);
        } catch (SQLException e) {
            System.err.println("Erreur vérification téléphone: " + e.getMessage());
            return false;
        }
    }
    
    public boolean emailExists(String email) {
        try {
            return patientDAO.emailExists(email) || utilisateurDAO.emailExists(email);
        } catch (SQLException e) {
            System.err.println("Erreur vérification email: " + e.getMessage());
            return false;
        }
    }
}