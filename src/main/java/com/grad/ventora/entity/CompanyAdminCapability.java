package com.grad.ventora.entity;

/**
 * Company-scoped administrative capabilities. These never grant platform-wide
 * administration and are independent from the member's business role.
 */
public enum CompanyAdminCapability {
    USERS_AND_ROLES,
    AUDIT_LOG,
    COMPANY_SETTINGS
}
