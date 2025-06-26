package org.example.danceacademy.business.exception;

public class EmailAlreadyInUseException extends RuntimeException {
    public EmailAlreadyInUseException(String message) {
        super("This email is already registered");
    }
}
