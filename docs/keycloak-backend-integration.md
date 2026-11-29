# Keycloak authentication (initial backend integration)

The API acts as an OAuth2 Resource Server. Keycloak authenticates users and issues access tokens; Spring Security validates JWT signatures and standard claims using the realm's OIDC discovery/JWK endpoints.

## Local configuration

The default local issuer is:

```
http://localhost:8081/realms/ventora
```

Override `spring.security.oauth2.resourceserver.jwt.issuer-uri` for other environments. The issuer must exactly match the token's `iss` claim and be reachable by the API process.

## Current endpoint

`GET /api/auth/me` requires:

```
Authorization: Bearer <access_token>
```

It returns selected identity claims from the validated JWT, including `sub`, username, email, email verification status, issuer, and expiration. The `sub` claim is the stable external identity key to associate with a future Ventora `AppUser`; username and email are mutable attributes.

Swagger/OpenAPI endpoints remain public for local API exploration. All other application endpoints require a valid bearer token.

## Testing with Postman

1. Obtain an access token from the `ventora-postman` OIDC client in the `ventora` realm.
2. Call `GET http://localhost:8080/api/auth/me`.
3. Set Authorization to Bearer Token and use the access token.
4. Confirm the response's `subject` matches the token's `sub` claim.

A request without a token should return HTTP 401. A malformed, expired, or wrong-issuer token should also be rejected.

## Scope of this first integration

This change validates Keycloak-issued JWTs and exposes the authenticated principal. It does not yet create/synchronize local AppUser records, implement profile editing, configure role/permission authorization, or set up production CORS and deployment URLs. Those are subsequent steps.
