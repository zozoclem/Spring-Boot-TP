package com.ynov.tp.domain.model;

import de.huxhorn.sulky.ulid.ULID;

import java.math.BigDecimal;

public record Stock(
        StockId id,
        Symbol symbol,
        Price price
) {

    public Stock {
        if (id == null) {
            throw new IllegalArgumentException("id cannot be null");
        }
        if (symbol == null) {
            throw new IllegalArgumentException("symbol cannot be null");
        }
        if (price == null) {
            throw new IllegalArgumentException("price cannot be null");
        }
    }

    /**
     * Factory method pour créer une nouvelle action.
     */
    public static Stock createNew(String symbol, BigDecimal price) {
        return new Stock(
                StockId.newId(),
                new Symbol(symbol),
                new Price(price)
        );
    }

    // ---------- Value object : StockId (ULID) --------------------------------------

    public record StockId(String value) {

        private static final ULID ulid = new ULID();

        public StockId {
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException("StockId cannot be null or empty");
            }
            value = value.trim();
        }

        public static StockId newId() {
            return new StockId(ulid.nextULID());
        }

        @Override
        public String toString() {
            return value;
        }
    }

    // ---------- Value object : Symbol ----------------------------------------------

    public record Symbol(String value) {

        public Symbol {
            if (value == null) {
                throw new IllegalArgumentException("Symbol cannot be null");
            }
            String trimmed = value.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("Symbol cannot be empty");
            }
            if (trimmed.length() > 10) {
                throw new IllegalArgumentException("Symbol cannot exceed 10 characters");
            }
            value = trimmed;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    // ---------- Value object : Price -----------------------------------------------

    public record Price(BigDecimal value) {

        public Price {
            if (value == null) {
                throw new IllegalArgumentException("Price cannot be null");
            }
            if (value.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Price must be >= 0");
            }
        }

        @Override
        public String toString() {
            return value.toString();
        }
    }
}
