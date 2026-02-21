package com.ophtalmo.models;

public class Utilisateur {
    private int idUser;
    private String email;
    private String password;
    private RoleUtilisateur role;
    private String nom;
    private String prenom;
    private Patient patient; 
    
    public enum RoleUtilisateur {
        PATIENT("Patient"),
        SECRETAIRE("Secrétaire"),
        MEDECIN("Médecin");
        
        private final String libelle;
        
        RoleUtilisateur(String libelle) {
            this.libelle = libelle;
        }
        
        public String getLibelle() {
            return libelle;
        }
        
        public static RoleUtilisateur fromString(String role) {
            for (RoleUtilisateur r : values()) {
                if (r.name().equalsIgnoreCase(role)) {
                    return r;
                }
            }
            return PATIENT;
        }
        
        public boolean isStaff() {
            return this == SECRETAIRE || this == MEDECIN;
        }
        
        public boolean isPatient() {
            return this == PATIENT;
        }
    }
    
    public Utilisateur() {}
    
    public Utilisateur(String email, String nom, String prenom, RoleUtilisateur role) {
        this.email = email;
        this.nom = nom;
        this.prenom = prenom;
        this.role = role;
    }
    
    // Getters et Setters
    public int getIdUser() { return idUser; }
    public void setIdUser(int idUser) { this.idUser = idUser; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public RoleUtilisateur getRole() { return role; }
    public void setRole(RoleUtilisateur role) { this.role = role; }
    
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    
    public String getNomComplet() {
        return nom + " " + prenom;
    }
    
    public boolean isStaff() {
        return role != null && role.isStaff();
    }
    
    public boolean isPatient() {
        return role != null && role.isPatient();
    }
    
    public boolean isMedecin() {
        return role == RoleUtilisateur.MEDECIN;
    }
    
    public boolean isSecretaire() {
        return role == RoleUtilisateur.SECRETAIRE;
    }
    
    @Override
    public String toString() {
        return getNomComplet() + " (" + role.getLibelle() + ")";
    }

	public void setActive(boolean b) {
		// TODO Auto-generated method stub
		
	}
}