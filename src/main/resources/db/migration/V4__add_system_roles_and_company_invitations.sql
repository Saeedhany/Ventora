CREATE TABLE user_system_roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role VARCHAR(40) NOT NULL,
    granted_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_user_system_role UNIQUE (user_id, role),
    KEY idx_user_system_roles_user (user_id),
    CONSTRAINT fk_user_system_roles_user
        FOREIGN KEY (user_id) REFERENCES app_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE company_invitations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    company_id BIGINT NOT NULL,
    invited_email VARCHAR(255) NOT NULL,
    business_role VARCHAR(40) NOT NULL,
    data_scope_type VARCHAR(30) NOT NULL,
    data_scope_id BIGINT DEFAULT NULL,
    object_data_scope JSON NOT NULL,
    administrative_capabilities JSON NOT NULL,
    invitation_message VARCHAR(2000) DEFAULT NULL,
    token_hash CHAR(64) NOT NULL,
    status VARCHAR(20) NOT NULL,
    invited_by_user_id BIGINT NOT NULL,
    accepted_by_user_id BIGINT DEFAULT NULL,
    expires_at DATETIME(6) NOT NULL,
    temporary_access_starts_at DATETIME(6) DEFAULT NULL,
    temporary_access_ends_at DATETIME(6) DEFAULT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    accepted_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_company_invitations_token_hash UNIQUE (token_hash),
    KEY idx_company_invitation_company_status (company_id, status),
    KEY idx_company_invitation_email (invited_email),
    KEY idx_company_invitation_expiry (expires_at),
    CONSTRAINT fk_company_invitation_company
        FOREIGN KEY (company_id) REFERENCES companies (id),
    CONSTRAINT fk_company_invitation_inviter
        FOREIGN KEY (invited_by_user_id) REFERENCES app_users (id),
    CONSTRAINT fk_company_invitation_acceptor
        FOREIGN KEY (accepted_by_user_id) REFERENCES app_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
