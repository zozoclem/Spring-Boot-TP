package com.ynov.tp.infrastructure.driving.rest.dto;

public record AuthResponse(
        String token,
        String login,
        String clientId
) {}