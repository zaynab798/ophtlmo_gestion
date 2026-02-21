package com.ophtalmo.exceptions;

public class PatientNotFoundException extends Exception {
    public PatientNotFoundException(String message) {
        super(message);
    }
    
    public PatientNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}