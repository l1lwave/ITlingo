package com.itlingo.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    /** HS256 needs a key of at least 256 bits (RFC 7518 section 3.2). */
    static final int MIN_SECRET_BYTES = 32;

    /** The default that used to be committed in application.yml; it is public, so it is rejected. */
    static final String OLD_PUBLIC_DEFAULT = "changeme-local-dev-jwt-secret-do-not-use-in-production";

    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtUtil(@Value("${jwt.secret:}") String secret, @Value("${jwt.expiration-ms}") long expirationMs) {
        this.signingKey = Keys.hmacShaKeyFor(validatedSecret(secret));
        this.expirationMs = expirationMs;
    }

    /**
     * Fails application start-up when the secret is missing, too short or the old public default.
     * The messages never contain the secret itself.
     */
    static byte[] validatedSecret(String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "JWT secret is not set: set JWT_SECRET or run scripts/init-dev-env.sh (see .env.example)");
        }
        if (OLD_PUBLIC_DEFAULT.equals(secret.trim())) {
            throw new IllegalStateException(
                    "JWT secret is the old public default value: set JWT_SECRET to a new random value");
        }
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("JWT secret is too short: JWT_SECRET must be at least "
                    + MIN_SECRET_BYTES + " bytes");
        }
        return bytes;
    }

    public String generateToken(String userId, String email) {
        return Jwts.builder()
                .subject(userId)
                .claim("email", email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(signingKey)
                .compact();
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUserId(String token) {
        return extractAllClaims(token).getSubject();
    }

    public boolean isTokenValid(String token) {
        try {
            return extractAllClaims(token).getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }
}
