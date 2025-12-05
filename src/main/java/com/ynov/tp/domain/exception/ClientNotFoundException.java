package com.ynov.tp.domain.exception;

public class ClientNotFoundException extends RuntimeException {

    private final String conflictField;

    public ClientNotFoundException(String id) {
        super("Client non trouvé avec l'id: " + id);
        this.conflictField = id;
    }

    public String getConflictField() {
        return conflictField;
    }
}
