package com.itlingo.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Google ID tokens are a few hundred bytes to ~1.5 KB; the cap only rejects absurd payloads early.
public record GoogleSignInRequest(
        @NotBlank @Size(max = 4096) String idToken
) {}
