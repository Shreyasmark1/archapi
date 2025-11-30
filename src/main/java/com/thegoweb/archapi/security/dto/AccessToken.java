package com.thegoweb.archapi.security.dto;

public record AccessToken (
        String userId,
        String fullName
){}
