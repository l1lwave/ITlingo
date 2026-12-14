package com.itlingo.auth.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.itlingo.auth.dto.AuthResponse;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GoogleLoginCodeStoreTest {

    private static final AuthResponse SESSION = new AuthResponse("app-jwt", "u-1", "Ada", "ada@example.com");

    /** A clock the test can move forward. */
    private static final class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-12-10T10:00:00Z");

        void advance(Duration d) {
            now = now.plus(d);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    private MutableClock clock;
    private GoogleLoginCodeStore store;

    @BeforeEach
    void setUp() {
        clock = new MutableClock();
        store = new GoogleLoginCodeStore(clock);
    }

    @Test
    void validCodeIsRedeemedOnce() {
        String code = store.issue(SESSION);

        assertThat(store.redeem(code)).contains(SESSION);
        assertThat(store.redeem(code)).isEmpty();
    }

    @Test
    void codeIsValidJustBeforeTheTtl() {
        String code = store.issue(SESSION);
        clock.advance(GoogleLoginCodeStore.TTL.minusMillis(1));

        assertThat(store.redeem(code)).contains(SESSION);
    }

    @Test
    void expiredCodeIsRejected() {
        String code = store.issue(SESSION);
        clock.advance(GoogleLoginCodeStore.TTL);

        assertThat(store.redeem(code)).isEmpty();
    }

    @Test
    void ttlIsAtMostSixtySeconds() {
        assertThat(GoogleLoginCodeStore.TTL).isLessThanOrEqualTo(Duration.ofSeconds(60));
    }

    @Test
    void unknownNullAndEmptyCodesAreRejected() {
        store.issue(SESSION);

        assertThat(store.redeem("not-a-code")).isEmpty();
        assertThat(store.redeem(null)).isEmpty();
        assertThat(store.redeem("")).isEmpty();
    }

    @Test
    void codesAreRandomUrlSafeAnd256Bits() {
        String first = store.issue(SESSION);
        String second = store.issue(SESSION);

        assertThat(first).isNotEqualTo(second).hasSize(43).matches("[A-Za-z0-9_-]+");
        assertThat(first).doesNotContain(SESSION.token());
    }

    @Test
    void expiredCodesArePurgedOnIssue() {
        store.issue(SESSION);
        store.issue(SESSION);
        clock.advance(GoogleLoginCodeStore.TTL);

        store.issue(SESSION);

        assertThat(store.pendingCount()).isEqualTo(1);
    }

    @Test
    void refusesNewCodesWhenTooManyArePending() {
        for (int i = 0; i < GoogleLoginCodeStore.MAX_PENDING; i++) {
            store.issue(SESSION);
        }

        assertThatThrownBy(() -> store.issue(SESSION)).isInstanceOf(IllegalStateException.class);
    }
}
