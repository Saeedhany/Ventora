# Company Membership Management

All endpoints require a valid Keycloak access token. Only active company owners and admins can manage memberships.

## List company members

`GET /api/v1/companies/{companyId}/members`

Returns active and suspended memberships, ordered by join date.

## Update a member's company role

`PATCH /api/v1/companies/{companyId}/members/{membershipId}/role`

Request:

```json
{
  "role": "MANAGER"
}
```

Supported company roles are `ADMIN`, `MANAGER`, `MEMBER`, and `VIEWER`. Ownership cannot be transferred through this endpoint. Only the owner can assign or change the `ADMIN` role. An admin cannot manage another admin. Users cannot modify their own membership.

## Suspend a member

`POST /api/v1/companies/{companyId}/members/{membershipId}/suspend`

Changes membership status from `ACTIVE` to `SUSPENDED`. Suspended users no longer satisfy active-membership checks.

## Reactivate a member

`POST /api/v1/companies/{companyId}/members/{membershipId}/reactivate`

Changes membership status from `SUSPENDED` to `ACTIVE`.

## Authorization rules

- Only active `OWNER` and `ADMIN` memberships can list or manage company members.
- An admin cannot change or suspend another admin.
- Only the owner can assign the admin role.
- The owner role cannot be changed or suspended through these endpoints.
- Users cannot modify their own membership.
- Membership IDs are always scoped to the company in the URL.
