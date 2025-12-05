package com.ynov.tp.domain.exception;

public class NoResourceFoundException extends RuntimeException {

    private final String resourcePath;

    public NoResourceFoundException(String resourcePath) {
        super("Aucune ressource trouvée pour le chemin : " + resourcePath);
        this.resourcePath = resourcePath;
    }

    public String getResourcePath() {
        return resourcePath;
    }
}
