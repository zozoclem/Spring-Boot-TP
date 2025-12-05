package com.ynov.tp.domain.model;

import de.huxhorn.sulky.ulid.ULID;

public record Client(
        ClientId id,
        Name firstName,
        Name lastName
) {

    public Client {
        if (id == null) {
            throw new IllegalArgumentException("id cannot be null");
        }
        if (firstName == null) {
            throw new IllegalArgumentException("firstName cannot be null");
        }
        if (lastName == null) {
            throw new IllegalArgumentException("lastName cannot be null");
        }
    }

    /**
     * Factory method pour créer un nouveau client à partir de String.
     */
    public static Client createNew(String firstName, String lastName) {
        return new Client(
                ClientId.newId(),
                new Name(firstName),
                new Name(lastName)
        );
    }

    // ---------- Value object : ClientId --------------------------------------

    public record ClientId(String value) {

        private static final ULID ulid = new ULID();

        public ClientId {
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException("ClientId ne peut pas être null ou vide");
            }
            value = value.trim();
        }

        public static ClientId newId() {
            return new ClientId(ulid.nextULID());
        }

        @Override
        public String toString() {
            return value;
        }
    }

    // ---------- Value object : Name ------------------------------------------

    public record Name(String value) {

        public Name {
            if (value == null) {
                throw new IllegalArgumentException("Le nom ne peut pas être null");
            }
            String trimmed = value.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("Le nom ne peut pas être vide");
            }
            if (trimmed.length() > 50) {
                throw new IllegalArgumentException("Le nom ne doit pas dépasser 50 caractères");
            }
            value = trimmed;
        }

        @Override
        public String toString() {
            return value;
        }
    }
}
