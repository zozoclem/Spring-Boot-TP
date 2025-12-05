package com.ynov.tp.domain.model;

import com.ynov.tp.domain.model.Client.ClientId;
import de.huxhorn.sulky.ulid.ULID;

import java.math.BigDecimal;

public record Account(
        AccountId id,
        ClientId clientId,
        AccountName name,
        AccountType type,
        Balance balance
) {

    public Account {
        if (id == null) throw new IllegalArgumentException("id cannot be null");
        if (clientId == null) throw new IllegalArgumentException("clientId cannot be null");
        if (name == null) throw new IllegalArgumentException("name cannot be null");
        if (type == null) throw new IllegalArgumentException("type cannot be null");
        if (balance == null) throw new IllegalArgumentException("balance cannot be null");
    }

    // -------------------------------------------------------------------------
    // Factory pour créer un compte vide
    // -------------------------------------------------------------------------
    public static Account createNew(String clientId, String name, String type) {
        AccountType accountType;
        try {
            accountType = AccountType.valueOf(type.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid account type: " + type +
                            " (allowed: COURANT, LIVRET_A, PEA, EPARGNE)"
            );
        }

        return new Account(
                AccountId.newId(),
                new ClientId(clientId),
                new AccountName(name),
                accountType,
                new Balance(BigDecimal.ZERO)
        );
    }

    // -------------------------------------------------------------------------
    // Value Object : AccountId
    // -------------------------------------------------------------------------
    public record AccountId(String value) {

        private static final ULID ulid = new ULID();

        public AccountId {
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException("AccountId cannot be null or empty");
            }
            value = value.trim();
        }

        public static AccountId newId() {
            return new AccountId(ulid.nextULID());
        }

        @Override
        public String toString() {
            return value;
        }
    }

    // -------------------------------------------------------------------------
    // Value Object : AccountName
    // -------------------------------------------------------------------------
    public record AccountName(String value) {

        public AccountName {
            if (value == null) throw new IllegalArgumentException("Account name cannot be null");
            String trimmed = value.trim();
            if (trimmed.isEmpty()) throw new IllegalArgumentException("Account name cannot be empty");
            if (trimmed.length() > 50)
                throw new IllegalArgumentException("Account name must be <= 50 characters");
            value = trimmed;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    // -------------------------------------------------------------------------
    // Enum : AccountType (courant, livret A, etc.)
    // -------------------------------------------------------------------------
    public enum AccountType {
        COURANT,
        LIVRET_A,
        PEA,
        EPARGNE;
    }

    // -------------------------------------------------------------------------
    // Value Object : Balance
    // -------------------------------------------------------------------------
    public record Balance(BigDecimal value) {

        public Balance {
            if (value == null) throw new IllegalArgumentException("Balance cannot be null");
        }

        @Override
        public String toString() {
            return value.toString();
        }
    }
}
