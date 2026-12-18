package com.example.santanderfoods.santanderfoods.Security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMillis;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expirationMillis) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expirationMillis = expirationMillis;
    }

    public String generateToken(String usuario) {
        Date fechaActual = new Date();
        Date expiration = new Date(fechaActual.getTime() + expirationMillis);

        return Jwts.builder()
                .subject(usuario)
                .issuedAt(fechaActual)
                .expiration(expiration)
                .signWith(signingKey)
                .compact();
    }

    public String extractSubject(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean isTokenValid(String token, String expectedSubject) {
        try {
            return expectedSubject.equals(extractSubject(token));
        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }
}
