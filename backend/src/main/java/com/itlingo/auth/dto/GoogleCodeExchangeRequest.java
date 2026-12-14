package com.itlingo.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Codes are 43 base64url characters (GoogleLoginCodeStore); anything else is rejected before lookup.
public record GoogleCodeExchangeRequest(
        @NotBlank @Size(max = 64) @Pattern(regexp = "[A-Za-z0-9_-]+") String code
) {}
