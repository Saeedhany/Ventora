package com.grad.ventora.dto;

import java.time.LocalDateTime;

public record CompanyMembershipResponse(
        Long membershipId,
        Long userId,
        String email,
        String displayName,
        String role,
        String status,
        String businessRole,
        String dataScopeType,
        Long dataScopeId,
        String jobTitle,
        LocalDateTime joinedAt
) {}
