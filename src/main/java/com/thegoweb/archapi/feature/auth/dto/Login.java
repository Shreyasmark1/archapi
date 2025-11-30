package com.thegoweb.archapi.feature.auth.dto;

public record Login(
        String email,
        String password
) { }
