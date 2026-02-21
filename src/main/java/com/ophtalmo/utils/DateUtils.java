package com.ophtalmo.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class DateUtils {
    
    private static final DateTimeFormatter DATE_FORMATTER = 
        DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FORMATTER = 
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter TIME_FORMATTER = 
        DateTimeFormatter.ofPattern("HH:mm");
    
    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMATTER) : "";
    }
    
    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DATETIME_FORMATTER) : "";
    }
    
    public static String formatTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(TIME_FORMATTER) : "";
    }
    
    public static LocalDate parseDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr, DATE_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }
    
    public static LocalDateTime parseDateTime(String dateTimeStr) {
        try {
            return LocalDateTime.parse(dateTimeStr, DATETIME_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }
    
    // Vérifier si une date est dans le futur
    public static boolean isFutureDate(LocalDateTime dateTime) {
        return dateTime != null && dateTime.isAfter(LocalDateTime.now());
    }
    
    // Vérifier si une date est aujourd'hui
    public static boolean isToday(LocalDate date) {
        return date != null && date.equals(LocalDate.now());
    }
    
    // Générer les créneaux horaires pour une journée
    public static List<LocalDateTime> generateCreneaux(LocalDate date) {
        LocalDateTime debut = date.atTime(8, 0);
        LocalDateTime fin = date.atTime(18, 0);
        
        return java.time.LocalTime.of(8, 0)
            .datesUntil(java.time.LocalTime.of(18, 0), java.time.Duration.ofMinutes(30))
            .map(time -> LocalDateTime.of(date, time))
            .collect(Collectors.toList());
    }
    
    // Exemple d'utilisation de Stream pour filtrer
    public static List<LocalDateTime> filterCreneauxDisponibles(
            List<LocalDateTime> tousCreneaux, 
            List<LocalDateTime> creneauxOccupes) {
        
        return tousCreneaux.stream()
            .filter(creneau -> !creneauxOccupes.contains(creneau))
            .collect(Collectors.toList());
    }
}