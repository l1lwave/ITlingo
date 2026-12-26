package com.itlingo.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Looser than RegisterRequest on purpose: accounts created before the 8-character / 72-byte rule must still be
// able to sign in, including those whose longer password BCrypt cut to 72 bytes. 1024 only bounds the input.
public record LoginRequest(
        @NotBlank @Email @Size(max = 255, message = "must have at most 255 characters") String email,
        @NotBlank @Size(max = 1024, message = "must have at most 1024 characters") String password
) {}
