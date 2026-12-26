package com.itlingo.auth.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

// Fail-fast validation of jwt.secret. The test secret is a throwaway constant, not a real key.
class JwtUtilTest {

    private static final String GOOD_SECRET = "test-only-secret-0123456789-abcdefghijklmnop";

    @Test
    void missingOrBlankSecretFailsStartup() {
        assertThatThrownBy(() -> new JwtUtil(null, 1000)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET");
        assertThatThrownBy(() -> new JwtUtil("", 1000)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not set");
        assertThatThrownBy(() -> new JwtUtil("   ", 1000)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not set");
    }

    @Test
    void oldPublicDefaultIsRejectedWithoutPrintingIt() {
        assertThatThrownBy(() -> new JwtUtil(JwtUtil.OLD_PUBLIC_DEFAULT, 1000))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("old public default")
                .message().doesNotContain(JwtUtil.OLD_PUBLIC_DEFAULT);
    }

    @Test
    void shortSecretIsRejectedWithoutPrintingIt() {
        String shortSecret = "a".repeat(JwtUtil.MIN_SECRET_BYTES - 1);
        assertThatThrownBy(() -> new JwtUtil(shortSecret, 1000))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("too short")
                .message().doesNotContain(shortSecret);
    }

    @Test
    void secretOfExactlyMinimumLengthIsAccepted() {
        JwtUtil jwtUtil = new JwtUtil("b".repeat(JwtUtil.MIN_SECRET_BYTES), 60_000);
        assertThat(jwtUtil.isTokenValid(jwtUtil.generateToken("u-1", "a@example.com"))).isTrue();
    }

    @Test
    void tokenRoundTripsAndForeignTokenIsInvalid() {
        JwtUtil jwtUtil = new JwtUtil(GOOD_SECRET, 60_000);
        String token = jwtUtil.generateToken("u-1", "a@example.com");

        assertThat(jwtUtil.isTokenValid(token)).isTrue();
        assertThat(jwtUtil.extractUserId(token)).isEqualTo("u-1");

        JwtUtil other = new JwtUtil(GOOD_SECRET + "-other", 60_000);
        assertThat(other.isTokenValid(token)).isFalse();
    }

    @Test
    void expiredTokenIsInvalid() {
        JwtUtil jwtUtil = new JwtUtil(GOOD_SECRET, -1000);
        assertThat(jwtUtil.isTokenValid(jwtUtil.generateToken("u-1", "a@example.com"))).isFalse();
    }
}
