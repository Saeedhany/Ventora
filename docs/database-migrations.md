# Database migrations (Flyway)

Ventora uses Flyway to own schema changes. SQL migrations live in `src/main/resources/db/migration` and use Flyway's versioned naming convention (`V2__description.sql`, `V3__description.sql`, ...).

## Initial baseline

`V1__baseline_schema.sql` describes the schema captured from the supplied `ventora_schema.sql` dump (MySQL 8.4.10, 2026-11-29). It contains table definitions and indexes/foreign keys only; it does not insert the dump's data or preserve its AUTO_INCREMENT counters.

- **Fresh database:** create an empty `ventora_db`, then start the application. Flyway runs V1 and creates all 51 tables.
- **Existing database created before Flyway:** take a verified backup first. The configured `spring.flyway.baseline-on-migrate=true` makes Flyway create its schema-history table and record baseline version 1 when it encounters a non-empty schema without Flyway history. It does not execute V1 against that database. This is safe only when the existing schema matches the supplied baseline. Do not point this setting at an unknown or partially initialized database.
- **After baseline:** add future schema changes as V2, V3, etc. Never edit a migration after it has been applied in an environment.

Hibernate is configured with `ddl-auto=validate`: it checks entity mappings against the migrated schema and does not create/update tables.

## Important operational notes

1. Back up the database before the first Flyway-enabled startup against any existing database.
2. The baseline is schema-only. Existing application rows remain in place when Flyway baselines an existing database.
3. The baseline intentionally has no `DROP TABLE` statements.
4. Flyway does not automatically repair schema drift. Resolve differences explicitly before treating an existing database as baselined.
5. The checked-in datasource credentials are currently local-development values. Use environment-specific secrets outside local development.
