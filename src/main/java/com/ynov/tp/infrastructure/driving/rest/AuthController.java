package com.ynov.tp.infrastructure.driving.rest;

import com.ynov.tp.domain.exception.InvalidCredentialsException;
import com.ynov.tp.domain.exception.UnauthorizedException;
import com.ynov.tp.domain.model.Client;
import com.ynov.tp.domain.model.Client.ClientId;
import com.ynov.tp.domain.model.Client.Name;
import com.ynov.tp.domain.model.User;
import com.ynov.tp.domain.model.User.Login;
import com.ynov.tp.domain.model.User.Password;
import com.ynov.tp.domain.usecase.CreateClient;
import com.ynov.tp.domain.usecase.CreateUser;
import com.ynov.tp.domain.usecase.FindUser;
import com.ynov.tp.domain.usecase.GetClient;
import com.ynov.tp.infrastructure.driving.rest.dto.AuthResponse;
import com.ynov.tp.infrastructure.driving.rest.dto.LoginRequest;
import com.ynov.tp.infrastructure.driving.rest.dto.RegisterRequest;
import com.ynov.tp.infrastructure.driving.security.JwtTokenService;
import com.ynov.tp.infrastructure.driving.security.Principal;
import com.ynov.tp.infrastructure.driving.rest.dto.ClientDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final CreateUser createUser;
    private final FindUser findUser;
    private final CreateClient createClient;
    private final GetClient getClient;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;

    public AuthController(CreateUser createUser,
                          FindUser findUser,
                          CreateClient createClient,
                          GetClient getClient,
                          PasswordEncoder passwordEncoder,
                          JwtTokenService jwtTokenService) {
        this.createUser = createUser;
        this.findUser = findUser;
        this.createClient = createClient;
        this.getClient = getClient;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
    }

    // -------------------------------------------------------------------------
    // POST /api/auth/register
    // -------------------------------------------------------------------------
    @Transactional
    @PostMapping("/register")
    @Operation(
            summary = "Inscrire un nouvel utilisateur",
            description = "Crée un client + un utilisateur, puis renvoie un token JWT pour l'authentifier."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Utilisateur créé et authentifié"),
            @ApiResponse(responseCode = "400", description = "Requête invalide (mot de passe, login, etc.)"),
            @ApiResponse(responseCode = "409", description = "Login déjà utilisé"),
            @ApiResponse(responseCode = "500", description = "Erreur interne")
    })
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@RequestBody RegisterRequest request) {
        // 1) Valider le mot de passe brut (peut lever IllegalArgumentException)
        User.validateRawPassword(request.password());

        // 2) Construire les value objects (peuvent aussi valider)
        Name firstName = new Name(request.firstName());
        Name lastName  = new Name(request.lastName());
        Login login    = new Login(request.login());

        // 3) Créer le client via le use case
        Client savedClient = createClient.handle(firstName, lastName);
        ClientId clientId  = savedClient.id();

        // 4) Encoder le mot de passe et créer le value object Password
        String encoded    = passwordEncoder.encode(request.password());
        Password password = new Password(encoded);

        // 5) Créer l'utilisateur
        User user = createUser.handle(login, password, clientId);

        // 6) Générer le token JWT
        String token = jwtTokenService.generate(
                user.login().value(),
                Map.of("clientId", user.clientId().value())
        );

        return new AuthResponse(token, user.login().value(), user.clientId().value());
    }

    // -------------------------------------------------------------------------
    // POST /api/auth/login
    // -------------------------------------------------------------------------
    @PostMapping("/login")
    @Operation(
            summary = "Authentifier un utilisateur",
            description = "Vérifie le login / mot de passe et renvoie un token JWT en cas de succès."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authentification réussie"),
            @ApiResponse(responseCode = "401", description = "Identifiants invalides"),
            @ApiResponse(responseCode = "400", description = "Requête invalide")
    })
    public AuthResponse login(@RequestBody LoginRequest request) {
        Login login = new Login(request.login());

        User user = findUser.byLogin(login)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.password().value())) {
            throw new InvalidCredentialsException();
        }

        String token = jwtTokenService.generate(
                user.login().value(),
                Map.of("clientId", user.clientId().value())
        );

        return new AuthResponse(token, user.login().value(), user.clientId().value());
    }

    // -------------------------------------------------------------------------
    // GET /api/auth/me
    // -------------------------------------------------------------------------
    @GetMapping("/me")
    @Operation(
            summary = "Informations du client connecté",
            description = "Retourne les informations du client associé au token JWT fourni."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client retourné avec succès"),
            @ApiResponse(responseCode = "401", description = "Utilisateur non authentifié"),
            @ApiResponse(responseCode = "404", description = "Client non trouvé")
    })
    public ClientDTO me() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Vous devez être authentifié pour accéder à cette ressource.");
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof Principal p)) {
            throw new UnauthorizedException("Type d'utilisateur non supporté pour l'authentification.");
        }

        ClientId clientId = new ClientId(p.clientId());
        Client client = getClient.handle(clientId);

        return toDTO(client);
    }

    private ClientDTO toDTO(Client client) {
        return new ClientDTO(
                client.id().value(),
                client.firstName().value(),
                client.lastName().value()
        );
    }
}
