package com.ophtalmo.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.function.Predicate;

public class Validator {
    
    // Interface fonctionnelle pour la validation
    @FunctionalInterface
    public interface ValidationRule<T> {
        boolean validate(T value);
    }
    
    // Règles de validation avec expressions lambda
    public static final ValidationRule<String> TELEPHONE_RULE = 
        tel -> tel != null && tel.matches("^(\\+33|0)[1-9](\\d{2}){4}$");
    
    public static final ValidationRule<String> NOM_RULE = 
        nom -> nom != null && nom.matches("^[A-Za-zÀ-ÿ\\s-]{2,50}$");
    
    public static final ValidationRule<String> PRENOM_RULE = 
        prenom -> prenom != null && prenom.matches("^[A-Za-zÀ-ÿ\\s-]{2,50}$");
    
    public static final ValidationRule<String> ADRESSE_RULE = 
        adresse -> adresse == null || adresse.matches("^[A-Za-z0-9À-ÿ\\s,.-]{5,200}$");
    
    public static final ValidationRule<LocalDate> DATE_NAISSANCE_RULE = 
        date -> date == null || date.isBefore(LocalDate.now());
    
    /*public static final ValidationRule<LocalDateTime> DATE_RDV_FUTUR_RULE = 
        date -> date != null && date.isAfter(LocalDateTime.now());*/
    
    public static final ValidationRule<String> MOTIF_RULE = 
        motif -> motif != null && motif.length() >= 3 && motif.length() <= 200;
    
    // Méthodes de validation génériques
    public static <T> ValidationResult validate(T value, ValidationRule<T> rule, String fieldName, String errorMessage) {
        if (rule.validate(value)) {
            return ValidationResult.success();
        } else {
            return ValidationResult.failure(fieldName, errorMessage);
        }
    }
    
    // Validation complète d'un patient
    public static ValidationResult validatePatient(String nom, String prenom, String telephone, 
                                                   String adresse, LocalDate dateNaissance) {
        ValidationResult result = new ValidationResult();
        
        result.combine(validate(nom, NOM_RULE, "nom", "Le nom doit contenir 2 à 50 caractères alphabétiques"));
        result.combine(validate(prenom, PRENOM_RULE, "prenom", "Le prénom doit contenir 2 à 50 caractères alphabétiques"));
        result.combine(validate(telephone, TELEPHONE_RULE, "telephone", "Numéro de téléphone invalide"));
        result.combine(validate(adresse, ADRESSE_RULE, "adresse", "Adresse invalide"));
        result.combine(validate(dateNaissance, DATE_NAISSANCE_RULE, "dateNaissance", "Date de naissance invalide"));
        
        return result;
    }
    
    // Validation d'un rendez-vous
    public static ValidationResult validateRendezVous(LocalDateTime dateHeure, String motif) {
        ValidationResult result = new ValidationResult();
        
        
        result.combine(validate(motif, MOTIF_RULE, "motif", 
            "Le motif doit contenir entre 3 et 200 caractères"));
        
        return result;
    }
    
    // Classe pour gérer les résultats de validation
    public static class ValidationResult {
        private boolean valid;
        private StringBuilder errors;
        
        private ValidationResult() {
            this.valid = true;
            this.errors = new StringBuilder();
        }
        
        public static ValidationResult success() {
            return new ValidationResult();
        }
        
        public static ValidationResult failure(String field, String message) {
            ValidationResult result = new ValidationResult();
            result.valid = false;
            result.errors.append("• ").append(field).append(": ").append(message).append("\n");
            return result;
        }
        
        public void combine(ValidationResult other) {
            if (!other.valid) {
                this.valid = false;
                this.errors.append(other.errors);
            }
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public String getErrorMessage() {
            return errors.toString();
        }
        
        public void throwIfInvalid() throws IllegalArgumentException {
            if (!valid) {
                throw new IllegalArgumentException("Validation failed:\n" + errors.toString());
            }
        }
    }
    
    // Exemples d'utilisation de Predicate (interface fonctionnelle)
    public static Predicate<String> isTelephoneValid() {
        return tel -> TELEPHONE_RULE.validate(tel);
    }
    
    public static Predicate<String> isNomValid() {
        return nom -> NOM_RULE.validate(nom);
    }
    
    
    // Validation avec Stream (exemple)
    public static boolean areAllTelephonesValid(java.util.List<String> telephones) {
        return telephones.stream()
            .allMatch(TELEPHONE_RULE::validate);
    }
}