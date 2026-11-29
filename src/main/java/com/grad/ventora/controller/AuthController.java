package com.grad.ventora.controller;

import com.grad.ventora.entity.AppUser;
import com.grad.ventora.user.service.AppUserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserService appUserService;

    public AuthController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @GetMapping("/me")
    public CurrentUserResponse currentUser(@AuthenticationPrincipal Jwt jwt) {
        AppUser appUser = appUserService.synchronizeFrom(jwt);

        return new CurrentUserResponse(
                appUser.getId(),
                appUser.getKeycloakUserId(),
                appUser.getKeycloakUsername(),
                appUser.getEmail(),
                appUser.isEmailVerified(),
                appUser.getDisplayName(),
                jwt.getIssuer() == null ? null : jwt.getIssuer().toString(),
                jwt.getExpiresAt()
        );
    }

    public record CurrentUserResponse(
            Long userId,
            String subject,
            String username,
            String email,
            Boolean emailVerified,
            String displayName,
            String issuer,
            Instant expiresAt
    ) {}
}
