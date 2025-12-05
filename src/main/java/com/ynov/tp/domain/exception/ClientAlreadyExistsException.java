package com.ynov.tp.domain.exception;

public class ClientAlreadyExistsException extends RuntimeException {

    private final String conflictField;

    public ClientAlreadyExistsException(String firstName, String lastName) {
        super("Client déjà existant: " + firstName + " " + lastName);
        this.conflictField = firstName + " " + lastName;
    }

    public String getConflictField() {
        return conflictField;
    }
}
