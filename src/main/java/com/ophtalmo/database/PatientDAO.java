package com.ophtalmo.database;

import com.ophtalmo.models.Patient;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PatientDAO {
    
	public boolean emailExists(String email) throws SQLException {
       
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM patients WHERE email = ?")) {
            
            stmt.setString(1, email);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
	
	public boolean telephoneExists(String telephone) throws SQLException {
	   
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM patients WHERE telephone = ?")) {
	        
	        stmt.setString(1, telephone);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                return rs.getInt(1) > 0;
	            }
	        }
	    }
	    return false;
	}
	public void createPatient(Patient patient) throws SQLException {
	    
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement("INSERT INTO patients (nom, prenom, telephone, adresse, date_naissance, email, password) VALUES (?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
	        
	        stmt.setString(1, patient.getNom());
	        stmt.setString(2, patient.getPrenom());
	        stmt.setString(3, patient.getTelephone()); // ← Téléphone fourni par l'utilisateur
	        
	        // Adresse (optionnelle)
	        if (patient.getAdresse() != null && !patient.getAdresse().trim().isEmpty()) {
	            stmt.setString(4, patient.getAdresse());
	        } else {
	            stmt.setNull(4, java.sql.Types.VARCHAR);
	        }
	        
	        // Date de naissance (optionnelle)
	        if (patient.getDateNaissance() != null) {
	            stmt.setDate(5, java.sql.Date.valueOf(patient.getDateNaissance()));
	        } else {
	            stmt.setNull(5, java.sql.Types.DATE);
	        }
	        
	        stmt.setString(6, patient.getEmail());
	        stmt.setString(7, patient.getPassword());
	        
	        stmt.executeUpdate();
	        
	        try (ResultSet rs = stmt.getGeneratedKeys()) {
	            if (rs.next()) {
	                patient.setId(rs.getInt(1));
	            }
	        }
	        
	        System.out.println("✅ Patient ajouté: " + patient.getNom() + " - Tél: " + patient.getTelephone());
	    }
	}
	    
	    public Optional<Patient> authenticatePatient(String email, String password) throws SQLException {
	       
	        
	        try (Connection conn = DatabaseConnection.getConnection();
	             PreparedStatement stmt = conn.prepareStatement( "SELECT * FROM patients WHERE email = ? AND password = ?")) {
	            
	            stmt.setString(1, email);
	            stmt.setString(2, password);
	            
	            try (ResultSet rs = stmt.executeQuery()) {
	                if (rs.next()) {
	                    Patient patient = new Patient();
	                    patient.setId(rs.getInt("id"));
	                    patient.setNom(rs.getString("nom"));
	                    patient.setPrenom(rs.getString("prenom"));
	                    patient.setTelephone(rs.getString("telephone"));
	                    patient.setAdresse(rs.getString("adresse"));
	                    patient.setEmail(rs.getString("email"));
	                    
	                    Date dateNaiss = rs.getDate("date_naissance");
	                    if (dateNaiss != null) {
	                        patient.setDateNaissance(dateNaiss.toLocalDate());
	                    }
	                    
	                    return Optional.of(patient);
	                }
	            }
	        }
	        return Optional.empty();
	    }
	
    
    public List<Patient> getAllPatients() throws SQLException {
        List<Patient> patients = new ArrayList<>();
       
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM patients ORDER BY nom, prenom")) {
            
            while (rs.next()) {
                Patient patient = new Patient();
                patient.setId(rs.getInt("id"));
                patient.setNom(rs.getString("nom"));
                patient.setPrenom(rs.getString("prenom"));
                patient.setTelephone(rs.getString("telephone"));
                patient.setAdresse(rs.getString("adresse"));
                
                Date dateNaissance = rs.getDate("date_naissance");
                if (dateNaissance != null) {
                    patient.setDateNaissance(dateNaissance.toLocalDate());
                }
                Date created_at = rs.getDate("created_at");
                if (created_at != null) {
                    patient.setDateNaissance(dateNaissance.toLocalDate());
                }
                
                patients.add(patient);
            }
        }
        System.out.println("Nombre de patients chargés: " + patients.size());
        return patients;
    }
    
    public Patient findPatientById(int id) throws SQLException {
        
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM patients WHERE id = ?")) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Patient patient = new Patient();
                    patient.setId(rs.getInt("id"));
                    patient.setNom(rs.getString("nom"));
                    patient.setPrenom(rs.getString("prenom"));
                    patient.setTelephone(rs.getString("telephone"));
                    patient.setAdresse(rs.getString("adresse"));
                    
                    Date dateNaissance = rs.getDate("date_naissance");
                    if (dateNaissance != null) {
                        patient.setDateNaissance(dateNaissance.toLocalDate());
                    }
                    
                    Date created_at = rs.getDate("created_at");
                    if (created_at != null) {
                        patient.setCreated_at(created_at.toLocalDate());
                    }
                    
                    return patient;
                }
            }catch (Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }
    
    public List<Patient> searchPatients(String searchTerm) throws SQLException {
        List<Patient> patients = new ArrayList<>();
        
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM patients WHERE nom LIKE ? OR prenom LIKE ? OR telephone LIKE ?")) {
            
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Patient patient = new Patient();
                    patient.setId(rs.getInt("id"));
                    patient.setNom(rs.getString("nom"));
                    patient.setPrenom(rs.getString("prenom"));
                    patient.setTelephone(rs.getString("telephone"));
                    patient.setAdresse(rs.getString("adresse"));
                    
                    Date dateNaissance = rs.getDate("date_naissance");
                    if (dateNaissance != null) {
                        patient.setDateNaissance(dateNaissance.toLocalDate());
                    }
                    Date created_at = rs.getDate("created_at");
                    if (created_at != null) {
                        patient.setCreated_at(created_at.toLocalDate());
                    }
                    
                    patients.add(patient);
                }
            }catch (Exception e) {
                e.printStackTrace();
            }
        }
        return patients;
    }
    
    public void updatePatient(Patient patient) throws SQLException {
       
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("UPDATE patients SET nom = ?, prenom = ?, telephone = ?, " +
                     "adresse = ?, date_naissance = ? WHERE id = ?")) {
            
            stmt.setString(1, patient.getNom());
            stmt.setString(2, patient.getPrenom());
            stmt.setString(3, patient.getTelephone());
            stmt.setString(4, patient.getAdresse());
            
            if (patient.getDateNaissance() != null) {
                stmt.setDate(5, Date.valueOf(patient.getDateNaissance()));
            } else {
                stmt.setNull(5, Types.DATE);
            }
            
            if (patient.getCreated_at() != null) {
                stmt.setDate(6, Date.valueOf(patient.getCreated_at()));
            } else {
                stmt.setNull(6, Types.DATE);
            }
            
            stmt.setInt(6, patient.getId());
            stmt.executeUpdate();
            System.out.println("Patient mis à jour: " + patient.getId());
        }catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void deletePatient(int id) throws SQLException {
        
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM patients WHERE id = ?")) {
            
            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("Patient supprimé: " + id);
        }catch (Exception e) {
            e.printStackTrace();
        }
    }
}