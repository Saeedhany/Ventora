package com.grad.ventora.dto;

import com.grad.ventora.entity.BusinessRole;
import com.grad.ventora.entity.DataScopeType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateInvitationRequest(
        @NotBlank @Email String email,
        @NotNull BusinessRole businessRole,
        @NotNull DataScopeType dataScopeType,
        Long dataScopeId,
        String objectDataScope,
        String administrativeCapabilities,
        String invitationMessage
) {}
