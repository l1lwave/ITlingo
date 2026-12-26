package com.itlingo.auth.exception;

/** A rate limit was exceeded (mapped to 429 with Retry-After). */
public class TooManyRequestsException extends RuntimeException {

    public static final String MESSAGE = "Too many requests, try again later";

    private final long retryAfterSeconds;

    public TooManyRequestsException(long retryAfterSeconds) {
        super(MESSAGE);
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}
