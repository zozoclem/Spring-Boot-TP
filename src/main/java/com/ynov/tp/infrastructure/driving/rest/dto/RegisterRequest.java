package com.ynov.tp.infrastructure.driving.rest.dto;

public record RegisterRequest(
        String login,
        String firstName,
        String lastName,
        String password
) {}