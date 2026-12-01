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
