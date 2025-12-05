package com.ynov.tp.infrastructure.driving.rest.dto;

import com.ynov.tp.domain.model.Stock;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Action boursière retournée par l'API")
public record StockDTO(

        @Schema(description = "Identifiant ULID de l'action", example = "01HZX4SK8W9JAWV8EXAMPLE")
        String id,

        @Schema(description = "Symbole boursier", example = "AAPL")
        String symbol,

        @Schema(description = "Prix actuel", example = "182.15")
        BigDecimal price
) {

    /**
     * Mapper domain → DTO (comme dans ClientDTO)
     */
    public static StockDTO fromDomain(Stock stock) {
        return new StockDTO(
                stock.id().value(),
                stock.symbol().value(),
                stock.price().value()
        );
    }
}
