package com.ophtalmo.exceptions;

public class RendezVousNotFoundException extends Exception {
    public RendezVousNotFoundException(String message) {
        super(message);
    }
    
    public RendezVousNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}