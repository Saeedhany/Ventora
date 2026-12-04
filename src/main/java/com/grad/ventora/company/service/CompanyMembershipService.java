package com.grad.ventora.company.service;

import com.grad.ventora.dto.CompanyMembershipResponse;
import com.grad.ventora.dto.UpdateMembershipRoleRequest;
import com.grad.ventora.entity.*;
import com.grad.ventora.exception.exceptions.ResourceNotFoundException;
import com.grad.ventora.repository.CompanyMembershipRepository;
import com.grad.ventora.user.service.AppUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CompanyMembershipService {
    private final CompanyMembershipRepository membershipRepository;
    private final AppUserService appUserService;

    @Transactional(readOnly = true)
    public List<CompanyMembershipResponse> list(Long companyId, Jwt jwt) {
        AppUser actor = appUserService.synchronizeFrom(jwt);
        requireManagementRole(actor.getId(), companyId);
        return membershipRepository.findByCompanyIdOrderByJoinedAtAsc(companyId)
                .stream().map(this::toResponse).toList();
    }

    public CompanyMembershipResponse updateRole(
            Long companyId, Long membershipId, UpdateMembershipRoleRequest request, Jwt jwt) {
        AppUser actor = appUserService.synchronizeFrom(jwt);
        CompanyMembership actorMembership = requireManagementRole(actor.getId(), companyId);
        CompanyMembership target = findMembership(companyId, membershipId);
        ensureTargetIsManageable(actorMembership, target, actor.getId());

        if (target.getRole() == CompanyRole.OWNER || request.role() == CompanyRole.OWNER) {
            throw new IllegalStateException("Company ownership cannot be changed through membership role management.");
        }
        if (actorMembership.getRole() == CompanyRole.ADMIN
                && (target.getRole() == CompanyRole.ADMIN || request.role() == CompanyRole.ADMIN)) {
            throw new AccessDeniedException("Only the company owner can manage administrator roles.");
        }

        target.setRole(request.role());
        return toResponse(target);
    }

    public CompanyMembershipResponse suspend(Long companyId, Long membershipId, Jwt jwt) {
        return changeStatus(companyId, membershipId, MembershipStatus.SUSPENDED, jwt);
    }

    public CompanyMembershipResponse reactivate(Long companyId, Long membershipId, Jwt jwt) {
        return changeStatus(companyId, membershipId, MembershipStatus.ACTIVE, jwt);
    }

    private CompanyMembershipResponse changeStatus(
            Long companyId, Long membershipId, MembershipStatus newStatus, Jwt jwt) {
        AppUser actor = appUserService.synchronizeFrom(jwt);
        CompanyMembership actorMembership = requireManagementRole(actor.getId(), companyId);
        CompanyMembership target = findMembership(companyId, membershipId);
        ensureTargetIsManageable(actorMembership, target, actor.getId());

        if (target.getRole() == CompanyRole.OWNER) {
            throw new IllegalStateException("The company owner cannot be suspended or reactivated through membership management.");
        }
        if (actorMembership.getRole() == CompanyRole.ADMIN && target.getRole() == CompanyRole.ADMIN) {
            throw new AccessDeniedException("Only the company owner can manage administrator memberships.");
        }
        if (target.getStatus() == newStatus) {
            throw new IllegalStateException("The membership is already " + newStatus.name().toLowerCase() + ".");
        }

        target.setStatus(newStatus);
        return toResponse(target);
    }

    private CompanyMembership requireManagementRole(Long userId, Long companyId) {
        CompanyMembership membership = membershipRepository
                .findByUserIdAndCompanyIdAndStatus(userId, companyId, MembershipStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found."));
        if (membership.getRole() != CompanyRole.OWNER && membership.getRole() != CompanyRole.ADMIN) {
            throw new AccessDeniedException("Only company owners and admins can manage company memberships.");
        }
        return membership;
    }

    private CompanyMembership findMembership(Long companyId, Long membershipId) {
        return membershipRepository.findByIdAndCompanyId(membershipId, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company membership not found."));
    }

    private void ensureTargetIsManageable(
            CompanyMembership actorMembership, CompanyMembership target, Long actorUserId) {
        if (target.getUser().getId().equals(actorUserId)) {
            throw new IllegalStateException("You cannot change your own company membership.");
        }
        if (actorMembership.getRole() == CompanyRole.ADMIN && target.getRole() == CompanyRole.OWNER) {
            throw new AccessDeniedException("Admins cannot manage the company owner.");
        }
    }

    private CompanyMembershipResponse toResponse(CompanyMembership membership) {
        AppUser user = membership.getUser();
        return new CompanyMembershipResponse(
                membership.getId(),
                user.getId(),
                user.getEmail(),
                user.getDisplayName(),
                membership.getRole().name(),
                membership.getStatus().name(),
                membership.getBusinessRole() == null ? null : membership.getBusinessRole().name(),
                membership.getDataScopeType() == null ? null : membership.getDataScopeType().name(),
                membership.getDataScopeId(),
                membership.getJobTitle(),
                membership.getJoinedAt()
        );
    }
}
