package com.thegoweb.archapi.security.component;


import com.thegoweb.archapi.feature.auth.dto.TransactionToken;
import com.thegoweb.archapi.security.dto.AccessToken;
import com.thegoweb.archapi.security.dto.RefreshToken;
import com.thegoweb.archapi.shared.utils.JwtUtil;
import com.thegoweb.archapi.shared.utils.StringUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class TokenProvider {

    @Value("${app.access-token-jwt-secret}")
    private String accessTokenJwtSecret;
    @Value("${app.access-token-expiration-ms}")
    private long accessTokenExpirationMs;

    @Value("${app.refresh-token-jwt-secret}")
    private String refreshTokenJwtSecret;
    @Value("${app.refresh-token-expiration-ms}")
    private long refreshTokenExpirationMs;

    @Value("${app.transaction-token-jwt-secret}")
    private String transactionTokenJwtSecret;
    @Value("${app.transaction-token-expiration-ms}")
    private long transactionTokenExpirationMs;

    // access token
    public String generateAccessToken(AccessToken accessToken) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", accessToken.userId());
        claims.put("fullName", accessToken.fullName());
        claims.put("payload", accessToken);
        return JwtUtil.createToken(claims, accessToken.userId(), accessTokenExpirationMs, accessTokenJwtSecret);
    }

    public AccessToken extractAccessToken(String token) {
        if (StringUtil.isEmpty(token) || _isAccessTokenExpired(token)) return null;

        try {
            return JwtUtil.extractClaim(token, accessTokenJwtSecret, "payload", AccessToken.class);
        } catch (Exception ex) {
            return null;
        }
    }

    private boolean _isAccessTokenExpired(String token){
        return JwtUtil.isTokenExpired(token, accessTokenJwtSecret);
    }

    // refresh token
    public String generateRefreshToken(RefreshToken refreshToken){
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", refreshToken.userId());
        claims.put("fullName", refreshToken.fullName());
        claims.put("payload", refreshToken);
        return JwtUtil.createToken(claims, refreshToken.userId(), refreshTokenExpirationMs, refreshTokenJwtSecret);
    }

    public RefreshToken extractRefreshToken(String token){
        if (StringUtil.isEmpty(token) || _isRefreshTokenExpired(token)) return null;

        try {
            return JwtUtil.extractClaim(token, refreshTokenJwtSecret, "payload", RefreshToken.class);
        } catch (Exception ex) {
            return null;
        }
    }

    private boolean _isRefreshTokenExpired(String token){
        return JwtUtil.isTokenExpired(token, refreshTokenJwtSecret);
    }

    // transaction token
    public String generateTransactionToken(TransactionToken transactionToken){
        Map<String, Object> claims = new HashMap<>();
        claims.put("tokenId", transactionToken.tokenId());
        claims.put("payload", transactionToken);
        return JwtUtil.createToken(claims, transactionToken.tokenId(), transactionTokenExpirationMs, transactionTokenJwtSecret);
    }

    public TransactionToken extractTransactionToken(String token){
        if (StringUtil.isEmpty(token) || _isTransactionTokenExpired(token)) return null;

        try {
            return JwtUtil.extractClaim(token, transactionTokenJwtSecret, "payload", TransactionToken.class);
        } catch (Exception ex) {
            return null;
        }
    }

    private boolean _isTransactionTokenExpired(String token){
        return JwtUtil.isTokenExpired(token, transactionTokenJwtSecret);
    }

    public Long getTransactionTokenExpirationMs(){
        return transactionTokenExpirationMs;
    }

}
