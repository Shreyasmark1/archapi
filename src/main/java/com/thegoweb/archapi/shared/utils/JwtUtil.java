package com.thegoweb.archapi.shared.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

public class JwtUtil {

    public static String createToken(Map<String, Object> claims, String subject, long expiryTime, String jwtSecret) {
        Key key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date((new Date()).getTime() + expiryTime))
                .signWith(key)
                .compact();
    }

    public static Boolean isTokenExpired(String token, String secret) {
        try {
            return extractExpiration(token, secret).before(new Date());
        } catch (ExpiredJwtException ex) {
            return true;
        } catch (JwtException ex) {
            return false;
        }
    }

    public static Date extractExpiration(String token, String secret) {
        return extractClaim(token, Claims::getExpiration, secret);
    }

    public static Date extractIssuedAt(String token, String secret) {
        return extractClaim(token, Claims::getIssuedAt, secret);
    }

    public static String extractSubject(String token, String secret) {
        return extractClaim(token, Claims::getSubject, secret);
    }

    public static String extractStringClaim(String token, String secret, String claimKey){
        return extractClaim(token, secret, claimKey, String.class);
    }

    public static <T> T extractClaim(String token, String secret, String claimKey,  Class<T> tClass) {
        final Claims claims = extractAllClaims(token, secret);
        // Claims.get(key, T.class) is the preferred way in jjwt to safely cast a claim
        return claims.get(claimKey, tClass);
    }

    private static <T> T extractClaim(String token, Function<Claims, T> claimsResolver, String secret) {
        final Claims claims = extractAllClaims(token, secret);
        return claimsResolver.apply(claims);
    }

    private static Claims extractAllClaims(String token, String jwtSecret) {
        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}