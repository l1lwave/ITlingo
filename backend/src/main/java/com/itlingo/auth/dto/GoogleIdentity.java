package com.itlingo.auth.dto;

/**
 * Identity taken from a Google sign-in whose email Google reports as verified (ADR 0010). Only these two
 * values are used; nothing else from Google's tokens is stored.
 */
public record GoogleIdentity(String email, String name) {}
