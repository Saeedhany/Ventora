package com.grad.ventora.auth.controller;

import com.grad.ventora.auth.dto.CurrentUserResponse;
import com.grad.ventora.entity.AppUser;
import com.grad.ventora.user.service.AppUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints related to the authenticated user's identity and account context.
 *
 * Authentication itself is delegated to Keycloak. Spring Security validates
 * the bearer token before this controller is invoked.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AppUserService appUserService;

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
}
