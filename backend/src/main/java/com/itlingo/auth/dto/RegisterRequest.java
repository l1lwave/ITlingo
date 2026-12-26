package com.itlingo.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// BCrypt uses only the first 72 bytes of a password, so a longer new password is refused, not cut silently.
public record RegisterRequest(
        @NotBlank @Size(min = 2, max = 100, message = "must have 2 to 100 characters") String name,
        @NotBlank @Email @Size(max = 255, message = "must have at most 255 characters") String email,
        @NotBlank @Size(min = 8, message = "must have at least 8 characters") @MaxUtf8Bytes(72) String password
) {}
