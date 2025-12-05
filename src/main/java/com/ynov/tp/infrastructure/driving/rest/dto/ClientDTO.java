package com.ynov.tp.infrastructure.driving.rest.dto;

import com.ynov.tp.domain.model.Client;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Client retourné par l'API")
public record ClientDTO(
        @Schema(description = "Identifiant ULID du client", example = "01HZX4SK8W9JAWV8EXAMPLE")
        String id,

        @Schema(description = "Prénom du client", example = "Jean")
        String firstName,

        @Schema(description = "Nom de famille du client", example = "Dupont")
        String lastName
) {

    public static ClientDTO fromDomain(Client c) {
        return new ClientDTO(
                c.id().value(),
                c.firstName().value(),
                c.lastName().value()
        );
    }


}
