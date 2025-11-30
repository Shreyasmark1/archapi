package com.thegoweb.archapi.security.dto;

public record RefreshToken (
        String userId,
        String fullName
){}
