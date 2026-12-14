package com.itlingo.auth.exception;

/** Thrown when Google sign-in is requested but no Google client ID is configured (mapped to 503). */
public class GoogleSignInUnavailableException extends RuntimeException {

    public GoogleSignInUnavailableException() {
        super("Google sign-in is not available");
    }
}
