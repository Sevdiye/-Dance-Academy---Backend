package org.example.danceacademy.business.exception;

public class DanceClassNotFoundException extends RuntimeException {
    public DanceClassNotFoundException(String message) {
        super(message);
    }
}
