package com.ophtalmo.database;

import com.ophtalmo.models.Patient;
import com.ophtalmo.models.RendezVous;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RendezVousDAO {
    
    public void createRendezVous(RendezVous rdv) throws SQLException {
        
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO rendez_vous (patient_id, date_heure, motif, statut, notes) " +
                     "VALUES (?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, rdv.getPatient().getId());
            stmt.setTimestamp(2, Timestamp.valueOf(rdv.getDateHeure()));
            stmt.setString(3, rdv.getMotif());
            stmt.setString(4, rdv.getStatut());
            stmt.setString(5, rdv.getNotes());
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    rdv.setId(rs.getInt(1));
                }
            }
            System.out.println("Rendez-vous créé avec ID: " + rdv.getId());
        }
    }
    
    // Méthode pour récupérer tous les rendez-vous
    public List<RendezVous> getAllRendezVous() throws SQLException {
        List<RendezVous> rendezVousList = new ArrayList<>();
       
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT r.*, p.nom, p.prenom, p.telephone " +
                     "FROM rendez_vous r " +
                     "JOIN patients p ON r.patient_id = p.id " +
                     "ORDER BY r.date_heure")) {
            
            while (rs.next()) {
                RendezVous rdv = new RendezVous();
                rdv.setId(rs.getInt("id"));
                
                Patient patient = new Patient();
                patient.setId(rs.getInt("patient_id"));
                patient.setNom(rs.getString("nom"));
                patient.setPrenom(rs.getString("prenom"));
                patient.setTelephone(rs.getString("telephone"));
                rdv.setPatient(patient);
                
                Timestamp timestamp = rs.getTimestamp("date_heure");
                if (timestamp != null) {
                    rdv.setDateHeure(timestamp.toLocalDateTime());
                }
                
                rdv.setMotif(rs.getString("motif"));
                rdv.setStatut(rs.getString("statut"));
                rdv.setNotes(rs.getString("notes"));
                
                rendezVousList.add(rdv);
            }
        }
        System.out.println("Nombre de rendez-vous chargés: " + rendezVousList.size());
        return rendezVousList;
    }
    
    public List<RendezVous> getRendezVousByPatient(int patientId) throws SQLException {
        List<RendezVous> rendezVousList = new ArrayList<>();
       
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement( "SELECT r.* FROM rendez_vous r WHERE r.patient_id = ? ORDER BY r.date_heure")) {
            
            stmt.setInt(1, patientId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    RendezVous rdv = new RendezVous();
                    rdv.setId(rs.getInt("id"));
                    
                    Timestamp timestamp = rs.getTimestamp("date_heure");
                    if (timestamp != null) {
                        rdv.setDateHeure(timestamp.toLocalDateTime());
                    }
                    
                    rdv.setMotif(rs.getString("motif"));
                    rdv.setStatut(rs.getString("statut"));
                    rdv.setNotes(rs.getString("notes"));
                    
                    rendezVousList.add(rdv);
                }
            }
        }
        return rendezVousList;
    }
    
    public boolean hasConflit(LocalDateTime dateHeure, int patientId) throws SQLException {
  
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM rendez_vous WHERE date_heure = ? AND patient_id = ? AND statut = 'PLANIFIE'")) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(dateHeure));
            stmt.setInt(2, patientId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    public boolean isCreneauLibre(LocalDateTime dateHeure) throws SQLException {
       
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM rendez_vous WHERE date_heure = ? AND statut = 'PLANIFIE'")) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(dateHeure));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) == 0;
                }
            }
        }
        return true;
    }
    
    public void updateRendezVous(RendezVous rdv) throws SQLException {
       
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("UPDATE rendez_vous SET patient_id = ?, date_heure = ?, motif = ?, " +
                     "statut = ?, notes = ? WHERE id = ?")) {
            
            stmt.setInt(1, rdv.getPatient().getId());
            stmt.setTimestamp(2, Timestamp.valueOf(rdv.getDateHeure()));
            stmt.setString(3, rdv.getMotif());
            stmt.setString(4, rdv.getStatut());
            stmt.setString(5, rdv.getNotes());
            stmt.setInt(6, rdv.getId());
            
            stmt.executeUpdate();
            System.out.println("Rendez-vous mis à jour: " + rdv.getId());
        }
    }
    
    // Méthode pour annuler un rendez-vous
    public void annulerRendezVous(int rdvId) throws SQLException {
      
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement( "UPDATE rendez_vous SET statut = 'ANNULE' WHERE id = ?")) {
            
            stmt.setInt(1, rdvId);
            stmt.executeUpdate();
            System.out.println("Rendez-vous annulé: " + rdvId);
        }
    }
    
    public void deleteRendezVous(int rdvId) throws SQLException {
        
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement( "DELETE FROM rendez_vous WHERE id = ?")) {
            
            stmt.setInt(1, rdvId);
            stmt.executeUpdate();
            System.out.println("Rendez-vous supprimé: " + rdvId);
        }
    }
    
    public List<RendezVous> getRendezVousByDate(LocalDate date) throws SQLException {
        List<RendezVous> rendezVousList = new ArrayList<>();
     
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT r.*, p.nom, p.prenom, p.telephone " +
                     "FROM rendez_vous r " +
                     "JOIN patients p ON r.patient_id = p.id " +
                     "WHERE DATE(r.date_heure) = ? " +
                     "ORDER BY r.date_heure")) {
            
            stmt.setDate(1, Date.valueOf(date));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    RendezVous rdv = new RendezVous();
                    rdv.setId(rs.getInt("id"));
                    
                    Patient patient = new Patient();
                    patient.setId(rs.getInt("patient_id"));
                    patient.setNom(rs.getString("nom"));
                    patient.setPrenom(rs.getString("prenom"));
                    patient.setTelephone(rs.getString("telephone"));
                    rdv.setPatient(patient);
                    
                    Timestamp timestamp = rs.getTimestamp("date_heure");
                    if (timestamp != null) {
                        rdv.setDateHeure(timestamp.toLocalDateTime());
                    }
                    
                    rdv.setMotif(rs.getString("motif"));
                    rdv.setStatut(rs.getString("statut"));
                    rdv.setNotes(rs.getString("notes"));
                    
                    rendezVousList.add(rdv);
                }
            }
        }
        return rendezVousList;
    }
    public void updateRendezVousStatut(int rdvId, String nouveauStatut) throws SQLException {
    
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("UPDATE rendez_vous SET statut = ? WHERE id = ?")) {
            
            stmt.setString(1, nouveauStatut);
            stmt.setInt(2, rdvId);
            
            stmt.executeUpdate();
            System.out.println("✅ Rendez-vous #" + rdvId + " statut changé à: " + nouveauStatut);
        }
    }
}