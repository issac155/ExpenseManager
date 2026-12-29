package com.expensemanager.expense.security;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;

@Component
public class JwtVerifier {

    private final SecretKey key;

 public JwtVerifier(
            @Value("${jwt.secret}") String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException(
                    "JWT secret must contain at least 32 bytes"
            );
        }
        this.key = Keys.hmacShaKeyFor(bytes);
    }

    public Long userIdFromAccessToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            if (!"access".equals(
                    claims.get("typ", String.class))) {
                return null;
            }

            return Long.valueOf(claims.getSubject());
        } catch (JwtException
                | IllegalArgumentException e) {

            return null;
        }
    }

}
