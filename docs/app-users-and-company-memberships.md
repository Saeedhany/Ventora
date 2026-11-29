# App users and company memberships

## Identity ownership

Keycloak remains the identity provider. It owns authentication credentials, usernames,
email verification, MFA, and login sessions. Ventora never stores passwords or access tokens.

Ventora identifies an external account by the OIDC `sub` claim, stored as
`app_users.keycloak_user_id`. The value is unique and is not based on email or username.

## Local application profile

The first authenticated request to `GET /api/auth/me` creates an `app_users` row when
one does not already exist for the token subject. Later requests refresh the cached
Keycloak username, email, and email-verification state.

Ventora-managed fields such as display name, profile picture, and phone number are not
overwritten during identity synchronization.

## Company membership

A user can have memberships in multiple companies. Each membership has its own role,
status, and job title. A unique constraint prevents duplicate memberships for the same
user and company.

Roles currently defined: `OWNER`, `ADMIN`, `MANAGER`, `MEMBER`, and `VIEWER`.
Statuses currently defined: `ACTIVE` and `SUSPENDED`.

Creating a user does not automatically create a company or membership. Membership
creation will be handled by company onboarding and invitation flows in a later step.

## Database migration note

The migration is named `V3__create_app_users_and_company_memberships.sql` because a
temporary V2 test migration was previously applied to a local development database.
That test migration file was later removed while its V2 success record remained in
`flyway_schema_history`.

On a database that still has that orphaned V2 history record, Flyway validation must be
resolved before the next application startup. Do not manually delete rows from
`flyway_schema_history`. First confirm the V2 record refers only to the temporary test
migration and that its test table has already been removed; then use Flyway's supported
repair operation to remove the missing migration record. Do not run repair against a
database whose V2 migration performed real application changes.

Fresh databases can apply V1 followed by V3.
