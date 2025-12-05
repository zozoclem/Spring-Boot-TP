package com.ynov.tp.domain.model;

import com.ynov.tp.domain.model.Client.ClientId;
import de.huxhorn.sulky.ulid.ULID;

public record User(
        UserId id,
        Login login,
        Password password,
        ClientId clientId
) {

    public User {
        if (id == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        if (login == null) {
            throw new IllegalArgumentException("Login cannot be null");
        }
        if (password == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        if (clientId == null) {
            throw new IllegalArgumentException("ClientId cannot be null");
        }
    }

    // ---------- Factory pour créer un nouvel user à partir de String ---------

    public static User createNew(String login, String rawPassword, ClientId clientId) {
        validateRawPassword(rawPassword);
        return new User(
                UserId.newId(),
                new Login(login),
                new Password(rawPassword), // ici encore en clair, il sera hashé en infra
                clientId
        );
    }

    // ---------- Validation du mot de passe "métier" --------------------------

    public static void validateRawPassword(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        // Min 8 caractères, au moins 1 maj, au moins 1 chiffre
        String regex = "^(?=.*[A-Z])(?=.*[0-9]).{8,}$";
        if (!rawPassword.matches(regex)) {
            throw new IllegalArgumentException("""
                    Invalid password:
                    - minimum 8 characters
                    - at least 1 uppercase letter
                    - at least 1 digit
                    """);
        }
    }

    // ---------- Value object : UserId (ULID) ---------------------------------

    public record UserId(String value) {

        private static final ULID ulid = new ULID();

        public UserId {
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException("UserId cannot be null or blank");
            }
            value = value.trim();
        }

        public static UserId newId() {
            return new UserId(ulid.nextULID());
        }

        @Override
        public String toString() {
            return value;
        }
    }

    // ---------- Value object : Login -----------------------------------------

    public record Login(String value) {

        public Login {
            if (value == null) {
                throw new IllegalArgumentException("Login cannot be null");
            }
            String trimmed = value.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("Login cannot be empty");
            }
            if (trimmed.length() > 50) {
                throw new IllegalArgumentException("Login too long (max 50 chars)");
            }
            value = trimmed;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    // ---------- Value object : Password --------------------------------------

    public record Password(String value) {

        public Password {
            if (value == null) {
                throw new IllegalArgumentException("Password cannot be null");
            }
            String trimmed = value.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("Password cannot be empty");
            }
            value = trimmed;
        }

        @Override
        public String toString() {
            return value;
        }
    }
}
