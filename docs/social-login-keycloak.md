# Google and GitHub login through Keycloak

Ventora delegates social authentication to Keycloak. Google and GitHub are configured as Keycloak Identity Providers; Spring Boot remains an OAuth2 Resource Server and does not implement separate Google/GitHub login flows.

## Architecture

1. The client starts the normal Ventora OIDC Authorization Code flow against the `ventora` realm.
2. Keycloak redirects the user to the selected external provider.
3. The provider authenticates the user and redirects back to Keycloak's broker callback.
4. Keycloak issues the normal Ventora access token.
5. Spring Security validates that token. The API identifies the local profile by the token's `sub` (Keycloak user ID), not by email or username.

The local profile synchronization in `AppUserService` therefore continues to work without provider-specific backend code.

## Create provider applications

Create a separate OAuth application for each provider. Keep the credentials in Keycloak, not in this repository, Postman collections, screenshots, or frontend code.

### Google

1. In Google Cloud Console, configure the OAuth consent screen / Google Auth Platform.
2. Create an OAuth client with application type **Web application**.
3. Use the callback URI displayed by Keycloak. For the local `ventora` realm and provider alias `google`, it is:

   ```
   http://localhost:8081/realms/ventora/broker/google/endpoint
   ```

4. Add the Google Client ID and Client Secret to the Keycloak Google Identity Provider.
5. If the Google consent screen is in Testing mode, add each tester under Test users.

### GitHub

1. In GitHub Developer Settings, create an **OAuth App**.
2. Use a local development homepage such as `http://localhost:8081`.
3. Set the Authorization callback URL to the exact callback URI displayed by Keycloak. For the local `ventora` realm and provider alias `github`, it is:

   ```
   http://localhost:8081/realms/ventora/broker/github/endpoint
   ```

4. Generate a GitHub client secret and enter the Client ID and Client Secret in the Keycloak GitHub Identity Provider.
5. If GitHub does not return an email address, check the provider scopes and the GitHub account's email privacy/verification settings. Only use a verified email address for account recovery or linking decisions.

> Callback URIs are environment-specific. Always copy the Redirect URI shown by the configured Keycloak provider instead of guessing it. The localhost values above are for local development only.

## Keycloak provider settings

For each provider:

- Use a stable alias: `google` or `github`.
- Set a user-facing display name.
- Keep **Trust Email** disabled unless the provider's email-verification guarantees and the deployment's policy have been explicitly reviewed.
- Keep automatic account-linking behavior disabled. Do not treat matching email strings alone as proof that two identities belong to the same person.
- Keep provider credentials only in Keycloak's protected configuration.
- Do not enable token storage unless Ventora has a concrete need to call the provider APIs later.

Keycloak's first-login flow handles first broker login and detects an existing local account with the same email. The user must complete the configured verification/authentication steps before linking the external identity to the existing account. Do not bypass that process for convenience.

## Account linking and local user identity

A successful link should attach the external provider identity to the existing Keycloak user. It should not create a second Keycloak user or a second Ventora `app_users` row.

Important rules:

- A matching email is a discovery signal, not sufficient authentication to link accounts.
- Complete Keycloak's existing-account verification flow and authenticate the existing Ventora account when prompted.
- After linking, confirm the provider appears under the user's **Account security → Linked accounts** page.
- Confirm the access token's `sub` is the same Keycloak user ID as before linking.
- Call `GET /api/auth/me` and confirm the same local `userId` is returned.
- Confirm the `app_users` table still has one row for that Keycloak subject.

The API's local identity key is Keycloak's `sub`. Do not change this to email: email addresses can change and are not stable identity keys.

## Test with Postman

Use the existing confidential test client `ventora-postman` and its Authorization Code with PKCE setup:

- Grant Type: **Authorization Code (With PKCE)**
- Callback URL: `https://oauth.pstmn.io/v1/callback`
- Authorize using browser: enabled (Google may reject embedded browser sign-in)
- Auth URL: `http://localhost:8081/realms/ventora/protocol/openid-connect/auth`
- Token URL: `http://localhost:8081/realms/ventora/protocol/openid-connect/token`
- Client ID: `ventora-postman`

Under **Auth Request**, add one enabled parameter for the provider being tested:

| Provider | Key | Value |
| --- | --- | --- |
| Google | `kc_idp_hint` | `google` |
| GitHub | `kc_idp_hint` | `github` |

Do not leave both provider hints enabled at the same time. Request a new token, complete provider authentication, then use the returned token to call:

```
GET http://localhost:8080/api/auth/me
Authorization: Bearer <access_token>
```

Never paste access tokens, refresh tokens, client secrets, authorization codes, or full token responses into issues, pull requests, chat, or logs.

## Production checklist

The local setup uses HTTP and localhost URLs and is not suitable for production. Before deployment:

- Use HTTPS for Keycloak, the application, and every registered provider callback.
- Register the production Keycloak broker callback URI with Google and GitHub.
- Use separate provider OAuth applications and secrets for development, staging, and production.
- Store provider secrets in a secrets manager or protected deployment configuration; never commit them.
- Rotate any provider secret that was exposed in a screenshot, chat, log, or source-control history.
- Configure the real production hostname, TLS, allowed redirect URIs, and Keycloak proxy settings.
- Review provider scopes, email verification behavior, first-login flow, and account-linking policy.
- Test new-user registration, existing-account linking, unverified/private email behavior, unlinking, and login after unlinking.
- Keep the Spring Boot API validating only tokens issued by the configured Ventora realm issuer.

## Verification record

The local development flow was manually exercised for Google and GitHub through Keycloak and Postman. The tested `GET /api/auth/me` response returned the existing local `userId` (`6`) and the existing account's email after social sign-in. The local `app_users` table was visually checked and still contained the existing three rows.

These are manual local checks, not automated CI/build results. Re-run them after changing Keycloak provider settings or upgrading Keycloak.
