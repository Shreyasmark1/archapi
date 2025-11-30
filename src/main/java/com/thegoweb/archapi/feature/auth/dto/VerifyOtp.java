package com.thegoweb.archapi.feature.auth.dto;

public record VerifyOtp(
        String otp,
        String transactionToken
) {
}
