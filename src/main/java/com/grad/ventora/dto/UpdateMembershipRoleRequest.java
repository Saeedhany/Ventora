package com.grad.ventora.dto;

import com.grad.ventora.entity.CompanyRole;
import jakarta.validation.constraints.NotNull;

public record UpdateMembershipRoleRequest(
        @NotNull CompanyRole role
) {}
