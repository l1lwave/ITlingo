package com.itlingo.auth.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.json.webtoken.JsonWebSignature;
import com.itlingo.auth.security.GoogleTokenVerifier.GoogleIdentity;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// The library verifier is mocked, so no call to Google is made. The payload checks in
// GoogleTokenVerifier (iss, aud, exp, email_verified) are exercised directly.
class GoogleTokenVerifierTest {

    private static final String CLIENT_ID = "client-123.apps.googleusercontent.com";
    private static final String TOKEN = "header.payload.signature";
    private static final Instant NOW = Instant.parse("2026-12-09T12:00:00Z");

    private GoogleIdTokenVerifier libraryVerifier;
    private GoogleTokenVerifier verifier;

    @BeforeEach
    void setUp() {
        libraryVerifier = mock(GoogleIdTokenVerifier.class);
        verifier = new GoogleTokenVerifier(CLIENT_ID, libraryVerifier, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static GoogleIdToken.Payload validPayload() {
        GoogleIdToken.Payload payload = new GoogleIdToken.Payload();
        payload.setIssuer("https://accounts.google.com");
        payload.setAudience(CLIENT_ID);
        payload.setExpirationTimeSeconds(NOW.getEpochSecond() + 600);
        payload.setEmail("ada@example.com");
        payload.setEmailVerified(true);
        payload.set("name", "Ada Lovelace");
        return payload;
    }

    private void givenLibraryReturns(GoogleIdToken.Payload payload) throws Exception {
        GoogleIdToken token = new GoogleIdToken(new JsonWebSignature.Header(), payload, new byte[0], new byte[0]);
        when(libraryVerifier.verify(TOKEN)).thenReturn(token);
    }

    @Test
    void validTokenReturnsEmailAndName() throws Exception {
        givenLibraryReturns(validPayload());

        assertThat(verifier.verify(TOKEN)).contains(new GoogleIdentity("ada@example.com", "Ada Lovelace"));
    }

    @Test
    void shortIssuerFormIsAccepted() throws Exception {
        GoogleIdToken.Payload payload = validPayload();
        payload.setIssuer("accounts.google.com");
        givenLibraryReturns(payload);

        assertThat(verifier.verify(TOKEN)).isPresent();
    }

    @Test
    void wrongAudienceIsRejected() throws Exception {
        GoogleIdToken.Payload payload = validPayload();
        payload.setAudience("someone-else.apps.googleusercontent.com");
        givenLibraryReturns(payload);

        assertThat(verifier.verify(TOKEN)).isEmpty();
    }

    @Test
    void wrongIssuerIsRejected() throws Exception {
        GoogleIdToken.Payload payload = validPayload();
        payload.setIssuer("https://evil.example.com");
        givenLibraryReturns(payload);

        assertThat(verifier.verify(TOKEN)).isEmpty();
    }

    @Test
    void unverifiedEmailIsRejected() throws Exception {
        GoogleIdToken.Payload payload = validPayload();
        payload.setEmailVerified(false);
        givenLibraryReturns(payload);

        assertThat(verifier.verify(TOKEN)).isEmpty();
    }

    @Test
    void missingEmailVerifiedClaimIsRejected() throws Exception {
        GoogleIdToken.Payload payload = validPayload();
        payload.setEmailVerified(null);
        givenLibraryReturns(payload);

        assertThat(verifier.verify(TOKEN)).isEmpty();
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        GoogleIdToken.Payload payload = validPayload();
        payload.setExpirationTimeSeconds(NOW.getEpochSecond() - 3600);
        givenLibraryReturns(payload);

        assertThat(verifier.verify(TOKEN)).isEmpty();
    }

    @Test
    void tokenRejectedByLibraryIsRejected() throws Exception {
        // GoogleIdTokenVerifier returns null for a bad signature, issuer, audience or expiry.
        when(libraryVerifier.verify(TOKEN)).thenReturn(null);

        assertThat(verifier.verify(TOKEN)).isEmpty();
    }

    @Test
    void malformedTokenIsRejected() throws Exception {
        when(libraryVerifier.verify(anyString())).thenThrow(new IllegalArgumentException("bad token"));

        assertThat(verifier.verify("not-a-jwt")).isEmpty();
    }

    @Test
    void securityOrKeyFetchErrorsAreRejected() throws Exception {
        when(libraryVerifier.verify(TOKEN))
                .thenThrow(new GeneralSecurityException("bad signature"))
                .thenThrow(new IOException("certs unavailable"));

        assertThat(verifier.verify(TOKEN)).isEmpty();
        assertThat(verifier.verify(TOKEN)).isEmpty();
    }

    @Test
    void emptyClientIdMeansNotConfiguredAndNothingIsVerified() throws Exception {
        GoogleTokenVerifier disabled = new GoogleTokenVerifier("  ", libraryVerifier, Clock.systemUTC());

        assertThat(disabled.isConfigured()).isFalse();
        assertThat(disabled.verify(TOKEN)).isEqualTo(Optional.empty());
        verify(libraryVerifier, never()).verify(anyString());
    }

    @Test
    void springConstructorWithEmptyClientIdIsDisabled() {
        assertThat(new GoogleTokenVerifier("").isConfigured()).isFalse();
    }

    @Test
    void springConstructorWithClientIdIsConfigured() {
        assertThat(new GoogleTokenVerifier(CLIENT_ID).isConfigured()).isTrue();
    }
}
