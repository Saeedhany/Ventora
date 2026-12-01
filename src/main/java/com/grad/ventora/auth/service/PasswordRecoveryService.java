package com.grad.ventora.auth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.springframework.http.HttpStatus.TOO_MANY_REQUESTS;

/**
 * Starts Keycloak's hosted UPDATE_PASSWORD action flow.
 * Ventora never creates or stores password-reset tokens.
 */
@Service
public class PasswordRecoveryService {

    private static final Logger log = LoggerFactory.getLogger(PasswordRecoveryService.class);
    private static final Duration REQUEST_INTERVAL = Duration.ofSeconds(60);
    private static final String GENERIC_MESSAGE =
            "If an account exists for this email, you'll receive a password reset link. Check your inbox and spam folder.";

    private final RestClient restClient;
    private final String serverUrl;
    private final String realm;
    private final String adminRealm;
    private final String clientId;
    private final String clientSecret;
    private final Clock clock = Clock.systemUTC();
    private final Map<String, Instant> lastRequests = new ConcurrentHashMap<>();

    public PasswordRecoveryService(
            RestClient.Builder restClientBuilder,
            @Value("${ventora.keycloak.server-url}") String serverUrl,
            @Value("${ventora.keycloak.realm}") String realm,
            @Value("${ventora.keycloak.admin-realm:ventora}") String adminRealm,
            @Value("${ventora.keycloak.admin-client-id}") String clientId,
            @Value("${ventora.keycloak.admin-client-secret}") String clientSecret
    ) {
        this.restClient = restClientBuilder.build();
        this.serverUrl = trimTrailingSlash(serverUrl);
        this.realm = realm;
        this.adminRealm = adminRealm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    public String requestPasswordReset(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        enforceRateLimit(normalizedEmail);

        try {
            String accessToken = obtainAdminAccessToken();
            List<?> users = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/admin/realms/{realm}/users")
                            .queryParam("email", normalizedEmail)
                            .queryParam("exact", true)
                            .build(realm))
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .body(List.class);

            if (users == null || users.isEmpty()) {
                return GENERIC_MESSAGE;
            }

            Object firstUser = users.getFirst();
            if (!(firstUser instanceof Map<?, ?> user) || !(user.get("id") instanceof String userId)) {
                log.warn("Keycloak returned a user without an identifier during password recovery.");
                return GENERIC_MESSAGE;
            }

            restClient.put()
                    .uri(serverUrl + "/admin/realms/" + realm + "/users/" + userId
                            + "/execute-actions-email?lifespan=900")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(List.of("UPDATE_PASSWORD"))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {
            // Keep the public response identical for existing and unknown accounts.
            // The server log retains the provider status for operational diagnosis.
            log.warn("Keycloak password-recovery request failed with status {}.",
                    exception.getStatusCode().value());
        }

        return GENERIC_MESSAGE;
    }

    private void enforceRateLimit(String normalizedEmail) {
        Instant now = clock.instant();
        AtomicBoolean limited = new AtomicBoolean(false);
        lastRequests.compute(normalizedEmail, (email, previous) -> {
            if (previous != null && Duration.between(previous, now).compareTo(REQUEST_INTERVAL) < 0) {
                limited.set(true);
                return previous;
            }
            return now;
        });

        if (limited.get()) {
            throw new ResponseStatusException(TOO_MANY_REQUESTS,
                    "Too many requests. Please wait 60 seconds before trying again.");
        }
    }

    private String obtainAdminAccessToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);

        Map<?, ?> response = restClient.post()
                .uri(serverUrl + "/realms/" + adminRealm + "/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(Map.class);

        Object token = response == null ? null : response.get("access_token");
        if (!(token instanceof String accessToken) || accessToken.isBlank()) {
            throw new IllegalStateException("Keycloak did not return an admin access token.");
        }
        return accessToken;
    }

    private String trimTrailingSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}
