# Local Keycloak

Keycloak runs alongside MySQL from the repository's root `compose.yml`.

## First-time setup (Windows PowerShell)

1. Copy the example environment file:

   ```powershell
   Copy-Item .env.example .env
   ```

2. Edit `.env` and replace `KEYCLOAK_ADMIN_PASSWORD` with a strong local development password. Do not commit `.env`.
3. Start the services:

   ```powershell
   docker compose up -d
   ```

4. Open the Keycloak Admin Console at [http://localhost:8081](http://localhost:8081) and sign in with the credentials from `.env`.

MySQL remains available at `localhost:3306`. Keycloak is exposed on `localhost:8081` so it does not conflict with the Spring Boot application on port 8080.

The `start-dev` command is for local development only. The named `keycloak_data` volume persists Keycloak's development database across container restarts. Do not use this configuration as-is for production; production requires a production database, TLS, hostname configuration, and secrets management.
