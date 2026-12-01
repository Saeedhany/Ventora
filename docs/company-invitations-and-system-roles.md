# Company invitations and platform roles

## Separate authorization scopes

- `SystemRole.SYSTEM_ADMIN` is a platform-wide role stored in `user_system_roles`.
- `CompanyRole.OWNER/ADMIN/MANAGER/MEMBER/VIEWER` is a company membership role.
- `BusinessRole` and the data-scope fields describe the member's business responsibility and data access inside that company. They do not grant platform-wide privileges.

System roles must only be granted through a trusted administrative/bootstrap process. There is intentionally no public self-assignment endpoint.

## Invitations

An active company OWNER or ADMIN can create and list invitations and revoke a pending invitation. The invitation assigns business responsibility and data scope; acceptance creates an ACTIVE company membership with the company role MEMBER.

The invitation token is generated using a cryptographically secure random generator. Only its SHA-256 hash is persisted. The raw token is returned once by the create endpoint so a trusted email-delivery integration can send it to the invited address. Do not log or persist the raw token.

Invitations expire after seven days. Acceptance requires an authenticated Keycloak identity with a verified email matching the invited address. A token can be accepted only once. Revoked, expired, accepted, mismatched-email, and invalid tokens are rejected.

## API

- `POST /api/v1/companies/{companyId}/invitations`
- `GET /api/v1/companies/{companyId}/invitations`
- `DELETE /api/v1/companies/{companyId}/invitations/{invitationId}`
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
