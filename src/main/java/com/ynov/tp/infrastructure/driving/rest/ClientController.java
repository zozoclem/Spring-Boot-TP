package com.ynov.tp.infrastructure.driving.rest;

import com.ynov.tp.domain.model.Client;
import com.ynov.tp.domain.model.Client.Name;
import com.ynov.tp.domain.model.Client.ClientId;
import com.ynov.tp.domain.usecase.CreateClient;
import com.ynov.tp.domain.usecase.GetClient;
import com.ynov.tp.domain.usecase.ListClients;
import com.ynov.tp.infrastructure.driving.rest.dto.ClientDTO;
import com.ynov.tp.infrastructure.driving.rest.dto.CreateClientRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Clients", description = "Operations sur les clients")
@RequestMapping("/api/clients")
public class ClientController {

    private final CreateClient createClient;
    private final ListClients listClients;
    private final GetClient getClient;

    public ClientController(CreateClient createClient,
                            ListClients listClients,
                            GetClient getClient) {
        this.createClient = createClient;
        this.listClients = listClients;
        this.getClient = getClient;
    }

    // --- GET : liste ---------------------------------------------------------

    @Operation(
            summary = "Lister tous les clients",
            description = "Retourne la liste complète des clients"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste retournée avec succès")
    })
    @GetMapping
    public List<ClientDTO> listClients() {
        return listClients.handle()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    // --- GET : par id --------------------------------------------------------

    @Operation(
            summary = "Récupérer un client",
            description = "Retourne le client qui correspond à l'id"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client retourné avec succès"),
            @ApiResponse(responseCode = "404", description = "Client non trouvé")
    })
    @GetMapping("/{id}")
    public ClientDTO getClientById(@PathVariable String id) {
        ClientId clientId = new ClientId(id);
        Client client = getClient.handle(clientId);
        return toDTO(client);
    }

    // --- POST : création -----------------------------------------------------

    @Operation(
            summary = "Créer un client",
            description = "Crée un nouveau client"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Client créé"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "409", description = "Client existe déjà")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientDTO create(@Valid @RequestBody CreateClientRequest dto) {
        Client created = createClient.handle(
                new Name(dto.firstName()),
                new Name(dto.lastName())
        );
        return toDTO(created);
    }

    // --- mapping domaine -> DTO ---------------------------------------------

    private ClientDTO toDTO(Client client) {
        return new ClientDTO(
                client.id().value(),
                client.firstName().value(),
                client.lastName().value()
        );
    }
}
