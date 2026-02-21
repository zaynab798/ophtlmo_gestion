package com.ophtalmo.models;

import java.time.LocalDateTime;

public class RendezVous {
    private int id;
    private Patient patient;
    private LocalDateTime dateHeure;
    private String motif;
    private String statut;
    private String notes;
    
    public RendezVous() {
        this.statut = "PLANIFIE";
    }
    
    public RendezVous(Patient patient, LocalDateTime dateHeure, String motif) {
        this();
        this.patient = patient;
        this.dateHeure = dateHeure;
        this.motif = motif;
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    
    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }
    
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
    
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    @Override
    public String toString() {
        return patient.getNom() + " - " + dateHeure + " (" + motif + ")";
    }
}