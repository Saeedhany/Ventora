package com.grad.ventora.auth.service;

import com.grad.ventora.auth.dto.RegisterRequest;
import com.grad.ventora.auth.dto.RegistrationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Provisions user accounts in Keycloak. Keycloak remains the source of truth
 * for credentials and authentication; Ventora never stores raw passwords.
 *
 * The confidential client and its service account must be configured in the
 * same realm where users are provisioned, with the realm-management
 * "manage-users" role only.
 */
@Service
public class AuthRegistrationService {

    private final RestClient restClient;
    private final String serverUrl;
    private final String realm;
    private final String adminRealm;
    private final String clientId;
    private final String clientSecret;

    public AuthRegistrationService(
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

    public RegistrationResponse register(RegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("Password and confirmation do not match.");
        }
        validatePassword(request.password());

        String accessToken = obtainAdminAccessToken();
        Map<String, Object> user = new HashMap<>();
        user.put("username", request.email().trim().toLowerCase());
        user.put("email", request.email().trim().toLowerCase());
        user.put("firstName", request.fullName().trim());
        user.put("enabled", true);
        user.put("emailVerified", false);
        user.put("requiredActions", new String[]{"VERIFY_EMAIL"});
        user.put("attributes", Map.of(
                "termsAcceptedAt", new String[]{Instant.now().toString()}
        ));
        user.put("credentials", new Object[]{
                Map.of(
                        "type", "password",
                        "value", request.password(),
                        "temporary", false
                )
        });

        String userId;
        try {
            var response = restClient.post()
                    .uri(serverUrl + "/admin/realms/" + realm + "/users")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(user)
                    .retrieve()
                    .toBodilessEntity();

            var location = response.getHeaders().getLocation();
            if (location == null || location.getPath() == null || location.getPath().isBlank()) {
                throw new IllegalStateException("Keycloak created the account but did not return its user location.");
            }
            String path = location.getPath();
            userId = path.substring(path.lastIndexOf('/') + 1);
            if (userId.isBlank()) {
                throw new IllegalStateException("Keycloak created the account but returned an invalid user location.");
            }
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 409) {
                throw new IllegalArgumentException("An account with this email already exists.");
            }
            throw new IllegalStateException(
                    "Unable to create the account in the identity provider. Please try again later."
            );
        }

        try {
            restClient.put()
                    .uri(serverUrl + "/admin/realms/" + realm + "/users/" + userId + "/send-verify-email")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {
            throw new IllegalStateException(
                    "Your account was created, but Keycloak could not send the verification email. Please contact support to resend it."
            );
        }

        return new RegistrationResponse(
                "Your account has been created. Check your email to verify your address before signing in."
        );
    }

    private String obtainAdminAccessToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);

        try {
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
        } catch (RestClientResponseException exception) {
            throw new IllegalStateException(
                    "Keycloak registration is not configured correctly. Check the service-account client credentials and permissions."
            );
        }
    }

    private void validatePassword(String password) {
        boolean valid = password.length() >= 12
                && password.matches(".*[A-Z].*")
                && password.matches(".*[a-z].*")
                && password.matches(".*\\d.*")
                && password.matches(".*[^A-Za-z0-9].*");

        if (!valid) {
            throw new IllegalArgumentException(
                    "Password must contain at least 12 characters, uppercase and lowercase letters, a number, and a symbol."
            );
        }
    }

    private String trimTrailingSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}
