package com.grad.ventora.user.service;

import com.grad.ventora.entity.AppUser;
import com.grad.ventora.repository.AppUserRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppUserService {

    private final AppUserRepository appUserRepository;

    public AppUserService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    /**
     * Creates the local Ventora profile on first authenticated request.
     * On later requests, refreshes identity-provider-managed fields only.
     * User-managed profile fields such as display name, picture and phone are preserved.
     */
    @Transactional
    public AppUser synchronizeFrom(Jwt jwt) {
        String keycloakUserId = jwt.getSubject();
        if (keycloakUserId == null || keycloakUserId.isBlank()) {
            throw new IllegalArgumentException("The access token does not contain a subject.");
        }

        String username = jwt.getClaimAsString("preferred_username");
        String email = jwt.getClaimAsString("email");
        Boolean emailVerifiedClaim = jwt.getClaimAsBoolean("email_verified");
        String identityName = jwt.getClaimAsString("name");

        AppUser appUser = appUserRepository.findByKeycloakUserId(keycloakUserId)
                .orElseGet(() -> {
                    AppUser newUser = new AppUser();
                    newUser.setKeycloakUserId(keycloakUserId);
                    newUser.setDisplayName(firstNonBlank(identityName, username, "Ventora User"));
                    return newUser;
                });

        appUser.setKeycloakUsername(username);
        appUser.setEmail(email);
        appUser.setEmailVerified(Boolean.TRUE.equals(emailVerifiedClaim));

        return appUserRepository.save(appUser);
    }

    private String firstNonBlank(String first, String second, String fallback) {
        if (first != null && !first.isBlank()) {
            return first;
        }
        if (second != null && !second.isBlank()) {
            return second;
        }
        return fallback;
    }
}
