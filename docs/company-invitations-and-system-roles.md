# Company invitations and platform roles

## Separate authorization scopes

- `SystemRole.SYSTEM_ADMIN` is a platform-wide role stored in `user_system_roles`.
- `CompanyRole.OWNER/ADMIN/MANAGER/MEMBER/VIEWER` is a company membership role.
- `BusinessRole` and the data-scope fields describe the member's business responsibility and data access inside that company. They do not grant platform-wide privileges.

System roles must only be granted through a trusted administrative/bootstrap process. There is intentionally no public self-assignment endpoint.

## Invitations

An active company OWNER or ADMIN can create and list invitations and revoke a pending invitation. The invitation assigns business responsibility and data scope; acceptance creates an ACTIVE company membership with the company role MEMBER.

The invitation token is generated using a cryptographically secure random generator. Only its SHA-256 hash is persisted. The raw token is sent only inside the invitation email link. It is never returned by the create endpoint, logged, or persisted. Only its SHA-256 hash is stored.

Invitations expire after seven days. Acceptance requires an authenticated Keycloak identity with a verified email matching the invited address. A token can be accepted only once. Revoked, expired, accepted, mismatched-email, and invalid tokens are rejected.


## Invitation email configuration

The backend sends invitation emails through Spring Mail. Configure these environment variables before starting the application:

- MAIL_HOST (Gmail: smtp.gmail.com)
- MAIL_PORT (Gmail: 587)
- MAIL_USERNAME (full sender email address)
- MAIL_PASSWORD (SMTP app password; do not commit it)
- VENTORA_MAIL_FROM (optional; defaults to MAIL_USERNAME)
- VENTORA_FRONTEND_URL (defaults to http://localhost:3000 until the frontend exists)

For Gmail, use an App Password with SMTP authentication and STARTTLS. Keycloak's SMTP configuration is separate from the Spring Boot application's mail configuration.

The email link points to /invitations/accept?token=... on the configured frontend base URL. The frontend does not exist yet; for now, use the token from the received email to test the backend preview and accept endpoints with Postman.

## API

- `POST /api/v1/companies/{companyId}/invitations`
- `GET /api/v1/companies/{companyId}/invitations`
- `DELETE /api/v1/companies/{companyId}/invitations/{invitationId}`
- `GET /api/v1/invitations/validate?token=...` (public, returns safe invitation details for the future acceptance screen)
- `POST /api/v1/invitations/accept`

The create request accepts `email`, `businessRole`, `dataScopeType`, optional `dataScopeId`, optional JSON strings for `objectDataScope` and `administrativeCapabilities`, and an optional message.

## Bootstrap the first system administrator

For initial local setup, create the relevant `app_users` row through the normal authenticated profile flow, then grant the role using a controlled database operation:

```sql
INSERT INTO user_system_roles (user_id, role, granted_at)
SELECT id, 'SYSTEM_ADMIN', CURRENT_TIMESTAMP(6)
FROM app_users
WHERE keycloak_user_id = '<trusted-keycloak-subject>';
```

Run this only for a verified operator account and never expose this SQL operation through a public endpoint.
