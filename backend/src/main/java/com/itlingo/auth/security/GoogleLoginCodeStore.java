package com.itlingo.auth.security;

import com.itlingo.auth.dto.AuthResponse;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Hands the app JWT from the Google callback to the frontend without putting the token in a URL (ADR 0010).
 *
 * <p>The callback stores the {@link AuthResponse} under a random one-time code and redirects to
 * {@code /login?code=...}; the frontend posts the code to {@code /api/auth/google/exchange}. A code is valid
 * for {@link #TTL} and can be redeemed once. State lives in this JVM only, so with several instances the
 * callback and the exchange must reach the same one (sticky sessions); one instance is the current setup.
 */
@Component
public class GoogleLoginCodeStore {

    static final Duration TTL = Duration.ofSeconds(60);
    /** Upper bound on codes waiting for exchange; keeps memory bounded if the callback is flooded. */
    static final int MAX_PENDING = 10_000;
    private static final int CODE_BYTES = 32;

    private record Pending(AuthResponse response, Instant expiresAt) {}

    private final ConcurrentHashMap<String, Pending> pending = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();
    private final Clock clock;

    @Autowired
    public GoogleLoginCodeStore() {
        this(Clock.systemUTC());
    }

    // Visible for tests: a controllable clock makes expiry deterministic.
    GoogleLoginCodeStore(Clock clock) {
        this.clock = clock;
    }

    /** Stores the response and returns a new 256-bit base64url code for it. */
    public String issue(AuthResponse response) {
        Instant now = clock.instant();
        pending.values().removeIf(p -> !now.isBefore(p.expiresAt()));
        if (pending.size() >= MAX_PENDING) {
            throw new IllegalStateException("Too many pending Google sign-ins");
        }
        byte[] bytes = new byte[CODE_BYTES];
        random.nextBytes(bytes);
        String code = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        pending.put(code, new Pending(response, now.plus(TTL)));
        return code;
    }

    /**
     * Returns the stored response and forgets the code, or empty when the code is unknown, already used or
     * expired. {@code remove} is atomic, so two concurrent redeems of one code cannot both succeed.
     */
    public Optional<AuthResponse> redeem(String code) {
        if (code == null || code.isEmpty()) {
            return Optional.empty();
        }
        Pending entry = pending.remove(code);
        if (entry == null || !clock.instant().isBefore(entry.expiresAt())) {
            return Optional.empty();
        }
        return Optional.of(entry.response());
    }

    int pendingCount() {
        return pending.size();
    }
}
