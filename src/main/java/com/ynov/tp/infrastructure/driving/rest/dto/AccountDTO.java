package com.ynov.tp.infrastructure.driving.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Représentation d'un compte bancaire")
public record AccountDTO(

        @Schema(
                description = "Identifiant unique du compte (ULID)",
                example = "01KAXYJ9M3Z6EH1TBPG5J5T7XM"
        )
        String id,

        @Schema(
                description = "Identifiant du client propriétaire du compte",
                example = "01KAXYH8N9N5QW4V9G3Z2J7KP"
        )
        String clientId,

        @Schema(
                description = "Nom du compte",
                example = "Compte courant principal"
        )
        String name,

        @Schema(
                description = "Type de compte",
                example = "COURANT",
                allowableValues = {"COURANT", "LIVRET_A", "PEA", "EPARGNE"}
        )
        String type,

        @Schema(
                description = "Solde actuel du compte",
                example = "0.00"
        )
        BigDecimal balance
) {}
