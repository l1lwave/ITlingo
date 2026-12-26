package com.itlingo.auth.security;

import com.itlingo.auth.exception.TooManyRequestsException;
import java.text.Normalizer;
import java.time.Duration;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Limits login attempts per email, whatever IP they come from. Unknown emails are counted in the same way, so
 * a 429 does not reveal whether the account exists.
 *
 * <p>Trade-off: somebody who knows an email can use up its attempts and block password login for that account
 * until the window ends. Existing sessions and Google sign-in are not affected.
 */
@Component
public class LoginAccountLimiter {

    private static final Duration WINDOW = Duration.ofMinutes(15);

    private final FixedWindowRateLimiter limiter;

    public LoginAccountLimiter(
            @Value("${security.rate-limit.login-per-account-per-15-minutes:20}") int attempts) {
        this.limiter = new FixedWindowRateLimiter(attempts, WINDOW);
    }

    /** Counts one attempt. Throws {@link TooManyRequestsException} when the email has none left. */
    public void check(String email) {
        long retryAfter = limiter.tryAcquire(normalise(email));
        if (retryAfter > 0) {
            throw new TooManyRequestsException(retryAfter);
        }
    }

    /** The form in which emails are counted: trimmed, Unicode-composed, lower case. */
    public static String normalise(String email) {
        return Normalizer.normalize(email.trim(), Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
    }
}
