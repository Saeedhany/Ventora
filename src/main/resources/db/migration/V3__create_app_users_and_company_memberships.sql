-- Creates Ventora application profiles and company memberships.
-- V3 is used because a local development database may already contain the
-- previously applied, temporary V2 Flyway test migration.

CREATE TABLE app_users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    keycloak_user_id VARCHAR(255) NOT NULL,
    keycloak_username VARCHAR(150) DEFAULT NULL,
    email VARCHAR(255) DEFAULT NULL,
    email_verified BIT(1) NOT NULL DEFAULT b'0',
    display_name VARCHAR(150) NOT NULL,
    profile_picture_url VARCHAR(1000) DEFAULT NULL,
    phone_number VARCHAR(30) DEFAULT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_app_users_keycloak_user_id UNIQUE (keycloak_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE company_memberships (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    company_id BIGINT NOT NULL,
    role VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL,
    job_title VARCHAR(150) DEFAULT NULL,
    joined_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_membership_user_company UNIQUE (user_id, company_id),
    KEY idx_membership_user (user_id),
    KEY idx_membership_company (company_id),
    CONSTRAINT fk_membership_user
        FOREIGN KEY (user_id) REFERENCES app_users (id),
    CONSTRAINT fk_membership_company
        FOREIGN KEY (company_id) REFERENCES companies (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
