package com.ynov.tp.domain.exception;

public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException() {
        super("L'utilisateur doit être authentifié pour accéder à cette ressource.");
    }

    public UnauthorizedException(String message) {
        super(message);
    }
}

