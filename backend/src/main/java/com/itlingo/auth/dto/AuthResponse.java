package com.itlingo.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/** {@code token} is left out of the JSON when it is null: the web app gets it in a cookie instead (ADR 0014). */
public record AuthResponse(
        @JsonInclude(JsonInclude.Include.NON_NULL) String token,
        String userId,
        String name,
        String email
) {
    public AuthResponse withoutToken() {
        return new AuthResponse(null, userId, name, email);
    }
}
