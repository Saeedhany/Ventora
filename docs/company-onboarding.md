# Company onboarding

## Endpoint

`POST /api/v1/companies/onboarding`

Requires a valid Keycloak bearer access token. The authenticated token subject identifies the Ventora `AppUser`; the client cannot provide an owner user ID or choose a company role.

## Request

Uses the existing `CompanyProfileRequest` fields. `companyName` is required for this onboarding endpoint; the other profile fields remain optional and follow the existing DTO validation constraints.

Example:

```json
{
  "companyName": "Acme Ltd",
  "legalName": "Acme Limited",
  "industry": "Software",
  "headquartersCountry": "Egypt",
  "headquartersCity": "Cairo",
  "organizationModel": "SINGLE_COMPANY"
}
```

## Behavior

1. Synchronizes/resolves the current `AppUser` from the verified JWT subject.
2. Creates a company with `DRAFT` profile status.
3. Creates an `ACTIVE` `CompanyMembership` for that user with role `OWNER`.
4. Returns the created company profile with HTTP 201.

The service method is transactional: company creation and owner membership creation commit together or roll back together.

The existing `/admin` company endpoints are retained unchanged by this onboarding change. Authorization and tenant-scoped access for company read/update endpoints remain separate follow-up work.
