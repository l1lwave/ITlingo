package com.itlingo.auth.security;

import java.time.Duration;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.LongSupplier;

/**
 * Thread-safe in-memory fixed-window counter: at most {@code limit} hits per key per window. State lives in
 * this JVM only, so with several instances each one counts separately.
 *
 * <p>Memory is bounded by {@code maxKeys}. When that many windows are open at once, the oldest one is
 * forgotten: refusing new keys instead would let a flood of distinct keys lock everybody out. Accepted limit:
 * whoever can send more than {@code maxKeys} distinct keys within one window (a very large botnet) can push out
 * a counter and so reset it early. Stopping such a flood is the job of the network in front of the app.
 */
class FixedWindowRateLimiter {

    static final int DEFAULT_MAX_KEYS = 50_000;

    private static final class Window {
        private final long startNanos;
        private int count;

        private Window(long startNanos) {
            this.startNanos = startNanos;
        }
    }

    private final int limit;
    private final long windowNanos;
    private final int maxKeys;
    private final LongSupplier nanoClock;
    // Insertion order is also start order and, as all windows have the same length, expiry order.
    private final Map<String, Window> windows = new LinkedHashMap<>();

    FixedWindowRateLimiter(int limit, Duration window) {
        // A monotonic clock, so changing the system time neither resets nor extends a window.
        this(limit, window, DEFAULT_MAX_KEYS, System::nanoTime);
    }

    // Visible for tests.
    FixedWindowRateLimiter(int limit, Duration window, int maxKeys, LongSupplier nanoClock) {
        if (limit < 1) throw new IllegalArgumentException("Rate limit must be at least 1");
        if (window.isNegative() || window.isZero()) throw new IllegalArgumentException("Window must be positive");
        if (maxKeys < 1) throw new IllegalArgumentException("maxKeys must be at least 1");
        this.limit = limit;
        this.windowNanos = window.toNanos();
        this.maxKeys = maxKeys;
        this.nanoClock = nanoClock;
    }

    /** Counts one hit. Returns 0 when it is allowed, otherwise the seconds until the window ends (at least 1). */
    synchronized long tryAcquire(String key) {
        long now = nanoClock.getAsLong();
        removeExpired(now);
        Window window = windows.get(key);
        if (window == null) {
            if (windows.size() >= maxKeys) {
                removeOldest();
            }
            window = new Window(now);
            windows.put(key, window);
        }
        if (window.count < limit) {
            window.count++;
            return 0;
        }
        long remainingNanos = windowNanos - (now - window.startNanos);
        return Math.max(1, Duration.ofNanos(remainingNanos).plusNanos(999_999_999).toSeconds());
    }

    synchronized int trackedKeys() {
        return windows.size();
    }

    private void removeExpired(long now) {
        Iterator<Window> oldestFirst = windows.values().iterator();
        while (oldestFirst.hasNext() && now - oldestFirst.next().startNanos >= windowNanos) {
            oldestFirst.remove();
        }
    }

    private void removeOldest() {
        Iterator<Window> oldestFirst = windows.values().iterator();
        oldestFirst.next();
        oldestFirst.remove();
    }
}
