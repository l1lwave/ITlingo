package com.itlingo.auth.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class FixedWindowRateLimiterTest {

    private static final Duration MINUTE = Duration.ofMinutes(1);

    /** Moved forward by hand; starts below zero because System.nanoTime() may be negative. */
    private long now = -5_000_000_000L;

    private FixedWindowRateLimiter limiter(int limit, int maxKeys) {
        return new FixedWindowRateLimiter(limit, MINUTE, maxKeys, () -> now);
    }

    private void advance(Duration duration) {
        now += duration.toNanos();
    }

    @Test
    void allowsUpToTheLimitThenReturnsTheSecondsLeft() {
        FixedWindowRateLimiter limiter = limiter(3, 10);
        for (int i = 0; i < 3; i++) {
            assertThat(limiter.tryAcquire("ip")).isZero();
        }
        advance(Duration.ofSeconds(20));

        assertThat(limiter.tryAcquire("ip")).isEqualTo(40);
        assertThat(limiter.tryAcquire("other")).isZero();
    }

    @Test
    void retryAfterIsRoundedUpAndTheNextWindowStartsEmpty() {
        FixedWindowRateLimiter limiter = limiter(1, 10);
        limiter.tryAcquire("ip");
        advance(MINUTE.minusMillis(1));
        assertThat(limiter.tryAcquire("ip")).isEqualTo(1);

        advance(Duration.ofMillis(1));

        assertThat(limiter.tryAcquire("ip")).isZero();
    }

    @Test
    void manyDistinctKeysInOneWindowNeverExceedTheMaximum() {
        FixedWindowRateLimiter limiter = limiter(1, 100);
        for (int i = 0; i < 10_000; i++) {
            assertThat(limiter.tryAcquire("ip-" + i)).isZero();
            assertThat(limiter.trackedKeys()).isLessThanOrEqualTo(100);
        }
        // Recent keys are still limited.
        assertThat(limiter.tryAcquire("ip-9999")).isPositive();
    }

    @Test
    void expiredWindowsAreRemoved() {
        FixedWindowRateLimiter limiter = limiter(1, 100);
        for (int i = 0; i < 50; i++) {
            limiter.tryAcquire("ip-" + i);
        }
        advance(MINUTE);
        limiter.tryAcquire("fresh");

        assertThat(limiter.trackedKeys()).isEqualTo(1);
    }

    @Test
    void concurrentHitsNeverExceedTheLimit() throws Exception {
        FixedWindowRateLimiter limiter = limiter(10, 100);
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Callable<Long>> hits = IntStream.range(0, 200)
                    .<Callable<Long>>mapToObj(i -> () -> limiter.tryAcquire("ip")).toList();
            int allowed = 0;
            for (Future<Long> hit : pool.invokeAll(hits)) {
                if (hit.get() == 0) allowed++;
            }
            assertThat(allowed).isEqualTo(10);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void invalidSettingsAreRejected() {
        assertThatThrownBy(() -> new FixedWindowRateLimiter(0, MINUTE)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new FixedWindowRateLimiter(1, Duration.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
