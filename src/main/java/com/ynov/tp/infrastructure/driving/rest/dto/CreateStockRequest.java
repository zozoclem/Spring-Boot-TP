package com.ynov.tp.infrastructure.driving.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateStockRequest(

        @Schema(description = "Symbole boursier", example = "AAPL")
        @NotBlank(message = "Le symbole est obligatoire")
        String symbol,

        @Schema(description = "Prix de l'action au moment de la création", example = "182.45")
        @NotNull(message = "Le prix est obligatoire")
        @Positive(message = "Le prix doit être strictement positif")
        BigDecimal price

) {}
