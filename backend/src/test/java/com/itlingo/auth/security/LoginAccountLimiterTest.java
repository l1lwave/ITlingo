package com.itlingo.auth.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import com.itlingo.auth.exception.TooManyRequestsException;
import org.junit.jupiter.api.Test;

class LoginAccountLimiterTest {

    @Test
    void differentSpellingsOfOneEmailShareTheLimit() {
        LoginAccountLimiter limiter = new LoginAccountLimiter(2);
        limiter.check("ada@example.com");
        limiter.check(" ADA@Example.com ");

        TooManyRequestsException e =
                catchThrowableOfType(TooManyRequestsException.class, () -> limiter.check("Ada@example.com"));

        assertThat(e.getRetryAfterSeconds()).isBetween(1L, 900L);
        assertThat(e.getMessage()).doesNotContainIgnoringCase("ada@");
        assertThatCode(() -> limiter.check("bob@example.com")).doesNotThrowAnyException();
    }
}
