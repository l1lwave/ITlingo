package com.itlingo.auth.exception;

/**
 * An account with the requested email already exists (mapped to 409). Messages are fixed texts and never
 * contain the email, so the response does not echo user data.
 */
public class AccountConflictException extends RuntimeException {

    public static final String EMAIL_TAKEN = "This email is already registered";
    public static final String PASSWORD_ACCOUNT_EXISTS =
            "An account with this email already exists. Sign in with your email and password.";

    public AccountConflictException(String message) {
        super(message);
    }
}
