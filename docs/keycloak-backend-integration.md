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

The API validates the required fields, matching passwords, the password strength rules (12+ characters, uppercase, lowercase, number and symbol), and acceptance of the Terms of Service and Privacy Policy. It provisions the account in Keycloak through the Admin REST API; raw passwords are never stored in the Ventora database. The user is created with the `VERIFY_EMAIL` required action. Keycloak remains responsible for authentication and credential lifecycle.

### Required Keycloak setup for registration

The registration service account must belong to the same `ventora` realm in which the API creates users. A service account in the `master` realm cannot be granted the target realm's `realm-management/manage-users` role as described in the previous setup.

1. In the `ventora` realm, create a confidential client named `ventora-registration`.
2. Enable **Client authentication** and **Service accounts roles** for that client.
3. Open the client's service account role mappings. Under **Client roles**, select `realm-management` and assign only `manage-users`. Do not grant broader realm-admin permissions.
4. Copy this client's secret into the local `.env` as `KEYCLOAK_ADMIN_CLIENT_SECRET`. Keep the real `.env` out of Git.
5. Keep `KEYCLOAK_ADMIN_REALM=ventora` so the service obtains its client-credentials token from the same realm. `KEYCLOAK_REALM` must also be `ventora` because this is the realm where new users are provisioned.
6. In the `ventora` realm, enable **Email as username**, disable duplicate emails, configure the password policy to require at least 12 characters, uppercase, lowercase, a digit and a special character, enable email verification, and configure SMTP so Keycloak can deliver verification messages.
7. Set `KEYCLOAK_ADMIN_CLIENT_ID`, `KEYCLOAK_ADMIN_REALM`, `KEYCLOAK_REALM` and `KEYCLOAK_SERVER_URL` as needed. When running Spring Boot from IntelliJ, add these variables to the Run Configuration (Docker Compose's `.env` file is not automatically loaded by a JVM launched from the IDE). In PowerShell, you can set them for the current terminal with `$env:KEYCLOAK_ADMIN_CLIENT_SECRET = "your-client-secret"` before launching the app.

Restart Spring Boot after changing environment variables. If the service account does not have `manage-users` in the `ventora` realm, registration will fail.

## Current-user endpoint

`GET /api/auth/me` requires:

```
Authorization: Bearer <access_token>
```

It returns the local Ventora user id and selected identity claims from the validated JWT, including `sub`, username, email, email verification status, issuer, and expiration. The `sub` claim is the stable external identity key; username and email are mutable attributes. The local profile is synchronized on this first authenticated request.

Swagger/OpenAPI endpoints remain public. Account registration is public; other application endpoints require a valid bearer token.

## Testing with Postman

1. Call `POST http://localhost:8080/api/auth/register` with the JSON body above and no Authorization header.
2. Confirm the account is created in the `ventora` realm and the response asks the user to complete email verification.
3. Obtain an access token from the `ventora-postman` OIDC client after completing the Keycloak verification step.
4. Call `GET http://localhost:8080/api/auth/me` with the bearer token.
5. Confirm the response's `subject` matches the token's `sub` claim.

A request to `/api/auth/me` without a token should return HTTP 401. A malformed, expired, or wrong-issuer token should also be rejected.

## Scope and next steps

This registration endpoint provisions accounts in Keycloak. Login, Google/GitHub identity providers, password recovery and reset flows are still managed by Keycloak and will be completed in subsequent work. Configure Google/GitHub identity providers and their secrets in Keycloak; do not put provider secrets in source control.
