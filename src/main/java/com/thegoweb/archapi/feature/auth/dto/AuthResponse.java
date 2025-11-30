package com.thegoweb.archapi.feature.auth.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String transactionToken
) {}
