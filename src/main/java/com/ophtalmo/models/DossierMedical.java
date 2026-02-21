package com.ophtalmo.models;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class DossierMedical {
    private int id;
    private Patient patient;
    private Map<LocalDate, String> consultations; 
    private String antecedents;
    private String allergies;
    private String traitementEnCours;
    private String observations;
    
    public DossierMedical() {
        this.consultations = new HashMap<>();
    }
    
    public DossierMedical(Patient patient) {
        this();
        this.patient = patient;
    }
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    
    public Map<LocalDate, String> getConsultations() { return consultations; }
    public void setConsultations(Map<LocalDate, String> consultations) { 
        this.consultations = consultations; 
    }
    
    public String getAntecedents() { return antecedents; }
    public void setAntecedents(String antecedents) { this.antecedents = antecedents; }
    
    public String getAllergies() { return allergies; }
    public void setAllergies(String allergies) { this.allergies = allergies; }
    
    public String getTraitementEnCours() { return traitementEnCours; }
    public void setTraitementEnCours(String traitementEnCours) { 
        this.traitementEnCours = traitementEnCours; 
    }
    
    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }
    
    public void ajouterConsultation(LocalDate date, String notes) {
        consultations.put(date, notes);
    }
    
    public String getDerniereConsultation() {
        if (consultations.isEmpty()) {
            return "Aucune consultation enregistrée";
        }
        LocalDate derniereDate = consultations.keySet().stream()
            .max(LocalDate::compareTo)
            .orElse(null);
        return derniereDate != null ? 
            "Dernière consultation: " + derniereDate + " - " + consultations.get(derniereDate) :
            "Aucune consultation";
    }
    
    @Override
    public String toString() {
        return "Dossier médical de " + (patient != null ? patient.getNom()+patient.getPrenom() : "patient inconnu");
    }
}