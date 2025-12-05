package com.ynov.tp.domain.exception;

public class ForbiddenException extends RuntimeException {

    public ForbiddenException() {
        super("L'utilisateur n'a pas les droits nécessaires pour accéder à cette ressource.");
    }

    public ForbiddenException(String message) {
        super(message);
    }
}
