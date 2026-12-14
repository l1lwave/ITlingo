package com.itlingo.auth.dto;

public record AuthResponse(
        String token,
        String userId,
        String name,
        String email
) {}
