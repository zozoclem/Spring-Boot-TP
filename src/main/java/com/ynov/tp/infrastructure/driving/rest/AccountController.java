package com.ynov.tp.infrastructure.driving.rest;

import com.ynov.tp.domain.exception.UnauthorizedException;
import com.ynov.tp.domain.model.Account;
import com.ynov.tp.domain.model.Account.AccountName;
import com.ynov.tp.domain.model.Account.AccountType;
import com.ynov.tp.domain.model.Client.ClientId;
import com.ynov.tp.domain.usecase.CreateAccount;
import com.ynov.tp.domain.usecase.ListAccounts;
import com.ynov.tp.infrastructure.driving.security.Principal;
import com.ynov.tp.infrastructure.driving.rest.dto.AccountDTO;
import com.ynov.tp.infrastructure.driving.rest.dto.CreateAccountRequest;
import com.ynov.tp.infrastructure.driving.rest.dto.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@Tag(name = "Accounts", description = "Opérations sur les comptes bancaires")
@RequestMapping("/api/accounts")
public class AccountController {

    private final CreateAccount createAccount;
    private final ListAccounts listAccounts;

    public AccountController(CreateAccount createAccount,
                             ListAccounts listAccounts) {
        this.createAccount = createAccount;
        this.listAccounts = listAccounts;
    }

    // --- GET : tous les comptes du client connecté ---------------------------

    @Operation(
            summary = "Lister les comptes du client connecté",
            description = "Retourne la liste de tous les comptes bancaires appartenant au client authentifié"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Liste des comptes retournée avec succès",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AccountDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Utilisateur non authentifié",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Accès refusé",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @GetMapping
    public List<AccountDTO> listAccounts() {
        String clientId = extractClientIdFromSecurityContext();
        ClientId newClientId = new ClientId(clientId);
        return listAccounts.handle(newClientId)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    // --- POST : création d'un compte pour le client connecté -----------------

    @Operation(
            summary = "Créer un compte pour le client connecté",
            description = "Crée un nouveau compte bancaire pour le client authentifié"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Compte créé avec succès",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AccountDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Requête invalide",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Utilisateur non authentifié",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Accès refusé",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountDTO create(@Valid @RequestBody CreateAccountRequest dto) {
        String clientId = extractClientIdFromSecurityContext();

        AccountType type;
        try {
            type = AccountType.valueOf(dto.type().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Invalid account type, allowed: COURANT, LIVRET_A, PEA, EPARGNE");
        }

        Account created = createAccount.handle(
                new ClientId(clientId),
                new AccountName(dto.name()),
                type,
                dto.initialBalance()
        );


        return toDTO(created);
    }

    // --- mapping domaine -> DTO ---------------------------------------------

    private AccountDTO toDTO(Account account) {
        return new AccountDTO(
                account.id().value(),
                account.clientId().value(),
                account.name().value(),
                account.type().name(),
                account.balance().value()
        );
    }

    // --- extraction du clientId depuis le JWT --------------------------------

    private String extractClientIdFromSecurityContext() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        // Pas d'authentification ou pas "vraiment" authentifié → 401
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Vous devez être authentifié pour accéder à cette ressource.");
        }

        Object principal = authentication.getPrincipal();

        // Si ce n'est pas ton Principal maison → on considère que l'utilisateur n'est pas authentifié comme attendu
        if (principal instanceof Principal p) {
            return p.clientId();
        }

        // Par sécurité : tout cas non géré = pas authentifié
        throw new UnauthorizedException("Vous devez être authentifié pour accéder à cette ressource.");
    }
}
