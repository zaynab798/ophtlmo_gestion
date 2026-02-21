package com.ophtalmo.database;

import com.ophtalmo.models.DossierMedical;
import com.ophtalmo.models.Patient;
import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class DossierMedicalDAO {
    
    public void createDossierMedical(DossierMedical dossier) throws SQLException {
      
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO dossiers_medicaux (patient_id, antecedents, allergies, " +
                     "traitement_en_cours, observations) VALUES (?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, dossier.getPatient().getId());
            stmt.setString(2, dossier.getAntecedents());
            stmt.setString(3, dossier.getAllergies());
            stmt.setString(4, dossier.getTraitementEnCours());
            stmt.setString(5, dossier.getObservations());
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    dossier.setId(rs.getInt(1));
                }
            }
            System.out.println("Dossier médical créé pour le patient: " + dossier.getPatient().getId());
        }
    }
    
    public DossierMedical getDossierMedicalByPatientId(int patientId) throws SQLException {
        
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM dossiers_medicaux WHERE patient_id = ?")) {
            
            stmt.setInt(1, patientId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    DossierMedical dossier = new DossierMedical();
                    dossier.setId(rs.getInt("id"));
                    
                    Patient patient = new Patient();
                    patient.setId(patientId);
                    dossier.setPatient(patient);
                    
                    dossier.setAntecedents(rs.getString("antecedents"));
                    dossier.setAllergies(rs.getString("allergies"));
                    dossier.setTraitementEnCours(rs.getString("traitement_en_cours"));
                    dossier.setObservations(rs.getString("observations"));
                    
                    chargerConsultations(dossier);
                    
                    return dossier;
                }
            }
        }
        return null;
    }
    
    public void updateDossierMedical(DossierMedical dossier) throws SQLException {
     
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("UPDATE dossiers_medicaux SET antecedents = ?, allergies = ?, " +
                     "traitement_en_cours = ?, observations = ? WHERE id = ?")) {
            
            stmt.setString(1, dossier.getAntecedents());
            stmt.setString(2, dossier.getAllergies());
            stmt.setString(3, dossier.getTraitementEnCours());
            stmt.setString(4, dossier.getObservations());
            stmt.setInt(5, dossier.getId());
            
            stmt.executeUpdate();
            System.out.println("Dossier médical mis à jour: " + dossier.getId());
            
            updateConsultations(dossier);
        }
    }
    
    public void ajouterConsultation(int dossierId, LocalDate date, String notes) throws SQLException {
     
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement( "INSERT INTO consultations (dossier_id, date_consultation, details) VALUES (?, ?, ?)")) {
            
            stmt.setInt(1, dossierId);
            stmt.setDate(2, Date.valueOf(date));
            stmt.setString(3, notes);
            
            stmt.executeUpdate();
            System.out.println("Consultation ajoutée au dossier: " + dossierId);
        }
    }
    
    private void chargerConsultations(DossierMedical dossier) throws SQLException {
        
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT date_consultation, details FROM consultations WHERE dossier_id = ? ORDER BY date_consultation")) {
            
            stmt.setInt(1, dossier.getId());
            
            try (ResultSet rs = stmt.executeQuery()) {
                Map<LocalDate, String> consultations = new HashMap<>();
                while (rs.next()) {
                    LocalDate date = rs.getDate("date_consultation").toLocalDate();
                    String details = rs.getString("details");
                    consultations.put(date, details);
                }
                dossier.setConsultations(consultations);
            }
        }
    }
    
    private void updateConsultations(DossierMedical dossier) throws SQLException {
       
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM consultations WHERE dossier_id = ?")) {
            
            stmt.setInt(1, dossier.getId());
            stmt.executeUpdate();
        }
        
       
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO consultations (dossier_id, date_consultation, details) VALUES (?, ?, ?)")) {
            
            for (Map.Entry<LocalDate, String> entry : dossier.getConsultations().entrySet()) {
                stmt.setInt(1, dossier.getId());
                stmt.setDate(2, Date.valueOf(entry.getKey()));
                stmt.setString(3, entry.getValue());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }
}