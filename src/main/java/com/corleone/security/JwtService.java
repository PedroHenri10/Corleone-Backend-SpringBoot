package com.corleone.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class JwtService {

    private final String secret;
    private final Long accessExpiration;
    private final Long refreshExpiration;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration}") Long accessExpiration,
                      @Value("${jwt.refresh-expiration}") Long refreshExpiration
    ) {
        this.secret = secret;
        this.accessExpiration = accessExpiration;
        this.refreshExpiration = refreshExpiration;
    }

    public String generateToken(String username) {
        return generateAccessToken(username);
    }

    public String generateAccessToken(String username) {
        return gerarToken(username, accessExpiration, "access");
    }

    public String generateRefreshToken(String username) {
        return gerarToken(username, refreshExpiration, "refresh");
    }

    private String gerarToken(String username, Long expiration, String tipo) {
        Algorithm algorithm = Algorithm.HMAC256(secret);

        Instant now = Instant.now();

        Instant expiresAt = now.plusMillis(expiration);

        return JWT.create()
                .withSubject(username)
                .withClaim("typ", tipo)
                .withIssuedAt(now)
                .withExpiresAt(expiresAt)
                .sign(algorithm);
    }

    public String extractUsername(String token) {
        Algorithm algorithm = Algorithm.HMAC256(secret);
        return JWT.require(algorithm)
                .build()
                .verify(token)
                .getSubject();
    }

    public boolean isTokenValid(String token) {
        return isTokenValid(token, "access");
    }

    public boolean isRefreshTokenValid(String token) {
        return isTokenValid(token, "refresh");
    }

    private boolean isTokenValid(String token, String tipo) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            JWT.require(algorithm)
                    .withClaim("typ", tipo)
                    .build()
                    .verify(token);
            return true;
        }catch(JWTVerificationException e) {
            return false;
        }
    }
}