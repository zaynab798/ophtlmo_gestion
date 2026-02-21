package com.ophtalmo.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Patient {
    private int id;
    private String nom;
    private String prenom;
    private String telephone;
    private String adresse;
    private String email;
    private String password;

    private LocalDate dateNaissance;
    private LocalDate created_at;
    private List<RendezVous> historiqueRendezVous;
    
    public Patient() {
        this.historiqueRendezVous = new ArrayList<>();
    }
    
    public Patient(String nom, String prenom, String telephone) {
        this();
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
    }
    
    public LocalDate getCreated_at() {
		return created_at;
	}

	public void setCreated_at(LocalDate created_at) {
		this.created_at = created_at;
	}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    
    public LocalDate getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(LocalDate dateNaissance) { this.dateNaissance = dateNaissance; }
    
    public List<RendezVous> getHistoriqueRendezVous() { return historiqueRendezVous; }
    public void setHistoriqueRendezVous(List<RendezVous> historiqueRendezVous) { 
        this.historiqueRendezVous = historiqueRendezVous; 
    }
    
    public void ajouterRendezVous(RendezVous rdv) {
        this.historiqueRendezVous.add(rdv);
    }
    
    @Override
    public String toString() {
        return nom + " " + prenom + " - " + telephone;
    }

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
}