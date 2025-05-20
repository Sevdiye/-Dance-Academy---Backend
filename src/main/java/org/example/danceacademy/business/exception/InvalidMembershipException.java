package org.example.danceacademy.business.exception;

public class InvalidMembershipException extends RuntimeException {
    public InvalidMembershipException() {
        super("Membership not found");
    }
}
