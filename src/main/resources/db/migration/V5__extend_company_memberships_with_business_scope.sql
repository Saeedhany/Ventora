-- Store the business responsibility and least-privilege scope granted on acceptance.
ALTER TABLE company_memberships
    ADD COLUMN business_role VARCHAR(40) DEFAULT NULL AFTER role,
    ADD COLUMN data_scope_type VARCHAR(30) DEFAULT NULL AFTER business_role,
    ADD COLUMN data_scope_id BIGINT DEFAULT NULL AFTER data_scope_type,
    ADD COLUMN object_data_scope JSON DEFAULT NULL AFTER data_scope_id,
    ADD COLUMN administrative_capabilities JSON DEFAULT NULL AFTER object_data_scope,
    ADD COLUMN temporary_access_starts_at DATETIME(6) DEFAULT NULL AFTER administrative_capabilities,
    ADD COLUMN temporary_access_ends_at DATETIME(6) DEFAULT NULL AFTER temporary_access_starts_at;
