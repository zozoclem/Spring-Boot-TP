package com.ynov.tp.infrastructure.driving.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Schema(description = "Requête de création d'un compte bancaire pour un client")
public record CreateAccountRequest(

        @Schema(
                description = "Nom du compte",
                example = "Compte courant principal"
        )
        @NotBlank(message = "Le nom du compte est obligatoire")
        @Size(min = 3, max = 50, message = "Le nom du compte doit contenir entre 3 et 50 caractères")
        String name,

        @Schema(
                description = "Type de compte",
                example = "COURANT",
                allowableValues = {"COURANT", "LIVRET_A", "PEA", "EPARGNE"}
        )
        @NotBlank(message = "Le type de compte est obligatoire")
        String type,

        @Schema(description = "Montant initial du compte (optionnel)", example = "150.00")
        BigDecimal initialBalance
) {}
