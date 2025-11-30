package com.thegoweb.archapi.feature.auth.dto;

public record Register(
        String fullName,
        String email,
        String password
) { }
