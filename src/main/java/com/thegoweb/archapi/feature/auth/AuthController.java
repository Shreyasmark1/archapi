package com.thegoweb.archapi.feature.auth;

import com.thegoweb.archapi.feature.auth.dto.*;
import com.thegoweb.archapi.shared.model.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody Register body){
        return ApiResponse.success(authService.register(body));
    }

    @PostMapping("/verify-otp")
    public ApiResponse<AuthResponse> verify(@Valid @RequestBody VerifyOtp body){
        return ApiResponse.success(authService.verifyOtp(body));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody Login body){
        return ApiResponse.success(authService.login(body));
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthResponse> refreshAccessToken(@Valid @RequestBody RefreshAuth body, HttpServletRequest request){
        return ApiResponse.success(authService.refreshAccessToken(body, request));
    }
}
