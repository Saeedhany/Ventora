package com.grad.ventora.dto;

import java.time.LocalDateTime;

public record InvitationResponse(
        Long id,
        Long companyId,
        String invitedEmail,
        String businessRole,
        String dataScopeType,
        String status,
        LocalDateTime expiresAt,
        String invitationToken
) {}
