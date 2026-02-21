package com.ophtalmo.exceptions;

public class ConflitRendezVousException extends Exception {
    public ConflitRendezVousException(String message) {
        super(message);
    }
    
    public ConflitRendezVousException(String message, Throwable cause) {
        super(message, cause);
    }
}