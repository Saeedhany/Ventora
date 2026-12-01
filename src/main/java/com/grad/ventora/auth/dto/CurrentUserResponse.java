package com.grad.ventora.auth.dto;

import java.time.Instant;

/**
 * Public representation of the currently authenticated Ventora user.
 */
public record CurrentUserResponse(
        Long userId,
        String subject,
        String username,
        String email,
        Boolean emailVerified,
        String displayName,
        String issuer,
        Instant expiresAt
) {
}
