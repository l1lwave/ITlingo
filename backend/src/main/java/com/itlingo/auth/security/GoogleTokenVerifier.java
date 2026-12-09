package com.itlingo.auth.security;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Verifies Google ID tokens for "Sign in with Google" (ADR 0009).
 *
 * <p>{@link GoogleIdTokenVerifier} checks the signature against Google's public keys (fetched and cached
 * by the library), the issuer, the audience and the expiry. The same claim checks are repeated on the
 * payload here as defence in depth, and {@code email_verified} must be true. Neither the token nor the
 * client ID is ever logged.
 */
@Component
public class GoogleTokenVerifier {

    /** Name and email taken from a verified token; nothing else from the token is used or stored. */
    public record GoogleIdentity(String email, String name) {}

    private static final Logger log = LoggerFactory.getLogger(GoogleTokenVerifier.class);
    private static final Set<String> ISSUERS = Set.of("accounts.google.com", "https://accounts.google.com");
    // Same tolerance GoogleIdTokenVerifier uses by default.
    private static final long CLOCK_SKEW_SECONDS = 300;

    private final String clientId;
    private final GoogleIdTokenVerifier verifier;
    private final Clock clock;

    @Autowired
    public GoogleTokenVerifier(@Value("${google.client-id:}") String clientId) {
        this(clientId, clientId == null || clientId.isBlank() ? null : defaultVerifier(clientId.trim()),
                Clock.systemUTC());
    }

    // Visible for tests: lets them inject a mocked library verifier and a fixed clock.
    GoogleTokenVerifier(String clientId, GoogleIdTokenVerifier verifier, Clock clock) {
        this.clientId = clientId == null ? "" : clientId.trim();
        this.verifier = verifier;
        this.clock = clock;
        if (!isConfigured()) {
            log.info("Google sign-in is disabled: google.client-id is not set");
        }
    }

    private static GoogleIdTokenVerifier defaultVerifier(String clientId) {
        return new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(List.of(clientId))
                .setIssuers(ISSUERS)
                .build();
    }

    /** True when a client ID is configured; otherwise the endpoint must answer 503. */
    public boolean isConfigured() {
        return !clientId.isEmpty() && verifier != null;
    }

    /**
     * Returns the identity from a valid token, or empty for any failure (bad signature, wrong issuer
     * or audience, expired, unverified email, malformed token, key fetch error). Callers map empty to a
     * generic 401 so no detail about the failure reaches the client.
     */
    public Optional<GoogleIdentity> verify(String idToken) {
        if (!isConfigured() || idToken == null || idToken.isBlank()) {
            return Optional.empty();
        }
        GoogleIdToken token;
        try {
            token = verifier.verify(idToken);
        } catch (Exception e) {
            // Exception class only: the message could echo parts of the token.
            log.debug("Google ID token verification failed: {}", e.getClass().getSimpleName());
            return Optional.empty();
        }
        if (token == null) {
            return Optional.empty();
        }
        GoogleIdToken.Payload payload = token.getPayload();
        if (payload == null
                || !ISSUERS.contains(payload.getIssuer())
                || payload.getAudienceAsList() == null
                || !payload.getAudienceAsList().contains(clientId)
                || !notExpired(payload)
                || !Boolean.TRUE.equals(payload.getEmailVerified())) {
            return Optional.empty();
        }
        String email = payload.getEmail();
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        Object name = payload.get("name");
        return Optional.of(new GoogleIdentity(email.trim(), name instanceof String s ? s.trim() : null));
    }

    private boolean notExpired(GoogleIdToken.Payload payload) {
        Long exp = payload.getExpirationTimeSeconds();
        return exp != null && clock.instant().getEpochSecond() <= exp + CLOCK_SKEW_SECONDS;
    }
}
