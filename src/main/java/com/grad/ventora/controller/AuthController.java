package com.grad.ventora.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/me")
    public CurrentUserResponse currentUser(@AuthenticationPrincipal Jwt jwt) {
        return new CurrentUserResponse(
                jwt.getSubject(),
                jwt.getClaimAsString("preferred_username"),
                jwt.getClaimAsString("email"),
                jwt.getClaimAsBoolean("email_verified"),
                jwt.getClaimAsString("name"),
                jwt.getIssuer() == null ? null : jwt.getIssuer().toString(),
                jwt.getExpiresAt()
        );
    }

    public record CurrentUserResponse(
            String subject,
            String username,
            String email,
            Boolean emailVerified,
            String name,
            String issuer,
            Instant expiresAt
    ) {}
}
