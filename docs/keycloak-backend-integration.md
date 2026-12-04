# Keycloak authentication and registration

The API acts as an OAuth2 Resource Server. Keycloak authenticates users and issues access tokens; Spring Security validates JWT signatures and standard claims using the realm's OIDC discovery/JWK endpoints.

## Local configuration

The default local issuer is:

```
http://localhost:8081/realms/ventora
```

Override `spring.security.oauth2.resourceserver.jwt.issuer-uri` for other environments. The issuer must exactly match the token's `iss` claim and be reachable by the API process.

## Account registration

`POST /api/auth/register` is public and accepts:

```json
{
  "fullName": "Alex Doe",
  "email": "alex@example.com",
  "password": "StrongPassword!123",
  "confirmPassword": "StrongPassword!123",
  "termsAccepted": true
}
```

The API validates required fields, matching passwords, password strength (12+ characters, uppercase, lowercase, number and symbol), and acceptance of the Terms of Service and Privacy Policy. It provisions the account in Keycloak through the Admin REST API; raw passwords are never stored in the Ventora database. The user is created with the `VERIFY_EMAIL` required action, then Ventora explicitly calls Keycloak's `send-verify-email` Admin API endpoint so the verification message is sent immediately.

### Required Keycloak setup

The service account must belong to the same `ventora` realm in which the API creates users.

1. In the `ventora` realm, create a confidential client named `ventora-registration`.
2. Enable **Client authentication** and **Service accounts roles**.
3. Under the service account's **Client roles**, select `realm-management` and assign only `manage-users`.
4. Copy the client secret into local `.env` as `KEYCLOAK_ADMIN_CLIENT_SECRET`. Never commit the real `.env`.
5. Keep `KEYCLOAK_ADMIN_REALM=ventora` and `KEYCLOAK_REALM=ventora`.
6. Enable email verification and configure SMTP in the `ventora` realm so Keycloak can deliver verification and password-reset messages.
7. When running Spring Boot from IntelliJ, add the Keycloak variables to the Run Configuration. Docker Compose's `.env` file is not automatically loaded by a JVM launched from the IDE.

Restart Spring Boot after changing environment variables.

## Forgot password

`POST /api/auth/forgot-password` is public and accepts:

```json
{
  "email": "alex@example.com"
}
```

The endpoint returns the same generic `202 Accepted` message for known and unknown email addresses to reduce account enumeration. Requests for the same normalized email are limited to one per 60 seconds; a repeated request during that interval returns `429 Too Many Requests`.

For an existing user, Ventora asks Keycloak to send its hosted `UPDATE_PASSWORD` action email with a 15-minute lifespan. Keycloak owns the one-time action token and password update; Ventora does not create or store reset tokens. SMTP must be configured in Keycloak. The reset form and expired/used/success screens are frontend responsibilities; the password is updated on Keycloak's hosted action page.

## Current-user endpoint

`GET /api/auth/me` requires:

```
Authorization: Bearer <access_token>
```

It returns the local Ventora user id and selected identity claims from the validated JWT, including `sub`, username, email, email verification status, issuer, and expiration. The `sub` claim is the stable external identity key; username and email are mutable attributes. The local profile is synchronized on this first authenticated request.

Swagger/OpenAPI, registration, and forgot-password endpoints are public. Other application endpoints require a valid bearer token.

## Testing with Postman

1. Call `POST http://localhost:8080/api/auth/register` with the registration JSON above and no Authorization header.
2. Confirm the account is created in the `ventora` realm.
3. Call `POST http://localhost:8080/api/auth/forgot-password` with an existing email and verify the generic response.
4. Repeat the same request immediately and verify HTTP 429.
5. Check the mailbox (including spam) for Keycloak's password update email. Complete the hosted action page.
6. Obtain an access token from the `ventora` OIDC client and call `GET /api/auth/me` with the bearer token.

A request to `/api/auth/me` without a token should return HTTP 401. A malformed, expired, or wrong-issuer token should also be rejected.

## Social login

Google and GitHub are configured as Keycloak Identity Providers. The API does not implement separate provider-specific OAuth flows; it continues to validate access tokens issued by the Ventora realm. See [Google and GitHub login through Keycloak](social-login-keycloak.md) for provider application setup, callback URIs, safe account linking, Postman testing, and production requirements.

## Scope and next steps

Provider OAuth credentials belong in Keycloak's protected configuration and must never be committed to source control. Do not enable automatic account linking based only on matching email addresses. Use Keycloak's existing-account verification flow, and preserve Keycloak's `sub` as the local identity key.
