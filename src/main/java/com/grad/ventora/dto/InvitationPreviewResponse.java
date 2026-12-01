package com.grad.ventora.dto;

import java.time.LocalDateTime;

public record InvitationPreviewResponse(
        String companyName,
        String invitedEmail,
        String businessRole,
        String status,
        LocalDateTime expiresAt
) {}
