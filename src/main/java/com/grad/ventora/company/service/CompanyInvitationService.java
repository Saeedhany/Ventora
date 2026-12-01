package com.grad.ventora.company.service;

import com.grad.ventora.dto.AcceptInvitationRequest;
import com.grad.ventora.dto.CreateInvitationRequest;
import com.grad.ventora.dto.InvitationResponse;
import com.grad.ventora.dto.InvitationPreviewResponse;
import com.grad.ventora.entity.*;
import com.grad.ventora.exception.exceptions.ResourceNotFoundException;
import com.grad.ventora.repository.*;
import com.grad.ventora.user.service.AppUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class CompanyInvitationService {
    private static final int TOKEN_BYTES = 32;
    private static final int EXPIRY_DAYS = 7;

    private final CompanyInvitationRepository invitationRepository;
    private final CompanyMembershipRepository membershipRepository;
    private final CompanyRepository companyRepository;
    private final AppUserRepository appUserRepository;
    private final AppUserService appUserService;
    private final InvitationEmailService invitationEmailService;
    private final SecureRandom secureRandom = new SecureRandom();

    public InvitationResponse create(Long companyId, CreateInvitationRequest request, Jwt jwt) {
        AppUser inviter = appUserService.synchronizeFrom(jwt);
        CompanyMembership inviterMembership = membershipRepository
                .findByUserIdAndCompanyIdAndStatus(inviter.getId(), companyId, MembershipStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found."));

        if (inviterMembership.getRole() != CompanyRole.OWNER
                && inviterMembership.getRole() != CompanyRole.ADMIN) {
            throw new AccessDeniedException("Only company owners and admins can invite members.");
        }

        if (inviterMembership.getRole() == CompanyRole.ADMIN
                && request.businessRole() == BusinessRole.GENERAL_MANAGER) {
            throw new AccessDeniedException("Only the company owner can invite a general manager.");
        }

        String email = request.email().trim().toLowerCase(Locale.ROOT);
        expireOldPendingInvitations(companyId);
        appUserRepository.findByEmailIgnoreCase(email).ifPresent(existingUser -> {
            if (membershipRepository.existsByUserIdAndCompanyId(existingUser.getId(), companyId)) {
                throw new IllegalStateException("This user is already a member of the company.");
            }
        });
        if (invitationRepository.existsByCompanyIdAndInvitedEmailIgnoreCaseAndStatus(
                companyId, email, InvitationStatus.PENDING)) {
            throw new IllegalStateException("A pending invitation already exists for this email.");
        }

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found."));

        String rawToken = generateToken();
        CompanyInvitation invitation = new CompanyInvitation();
        invitation.setCompany(company);
        invitation.setInvitedEmail(email);
        invitation.setBusinessRole(request.businessRole());
        invitation.setDataScopeType(request.dataScopeType());
        invitation.setDataScopeId(request.dataScopeId());
        invitation.setObjectDataScope(defaultJson(request.objectDataScope()));
        invitation.setAdministrativeCapabilities(defaultJson(request.administrativeCapabilities()));
        invitation.setInvitationMessage(request.invitationMessage());
        invitation.setTokenHash(sha256(rawToken));
        invitation.setInvitedBy(inviter);
        invitation.setStatus(InvitationStatus.PENDING);
        invitation.setExpiresAt(LocalDateTime.now().plusDays(EXPIRY_DAYS));

        CompanyInvitation saved = invitationRepository.save(invitation);
        invitationEmailService.sendInvitation(saved, rawToken);
        return toResponse(saved);
    }

    public List<InvitationResponse> list(Long companyId, Jwt jwt) {
        AppUser user = appUserService.synchronizeFrom(jwt);
        requireInviteManagementRole(user.getId(), companyId);
        expireOldPendingInvitations(companyId);
        return invitationRepository.findByCompanyIdOrderByCreatedAtDesc(companyId)
                .stream().map(this::toResponse).toList();
    }

    public void revoke(Long companyId, Long invitationId, Jwt jwt) {
        AppUser user = appUserService.synchronizeFrom(jwt);
        requireInviteManagementRole(user.getId(), companyId);
        CompanyInvitation invitation = invitationRepository.findById(invitationId)
                .filter(item -> item.getCompany().getId().equals(companyId))
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found."));
        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new IllegalStateException("Only pending invitations can be revoked.");
        }
        invitation.setStatus(InvitationStatus.REVOKED);
    }


    @Transactional(readOnly = true)
    public InvitationPreviewResponse preview(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException("Invitation token is required.");
        }

        CompanyInvitation invitation = invitationRepository.findByTokenHash(sha256(rawToken))
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found or invalid."));

        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new IllegalStateException("This invitation is no longer pending.");
        }
        if (invitation.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("This invitation has expired.");
        }

        return new InvitationPreviewResponse(
                invitation.getCompany().getCompanyName(),
                invitation.getInvitedEmail(),
                invitation.getBusinessRole().name(),
                invitation.getStatus().name(),
                invitation.getExpiresAt()
        );
    }

    public void accept(AcceptInvitationRequest request, Jwt jwt) {
        AppUser invitedUser = appUserService.synchronizeFrom(jwt);
        if (!invitedUser.isEmailVerified() || invitedUser.getEmail() == null) {
            throw new AccessDeniedException("A verified email address is required to accept an invitation.");
        }

        CompanyInvitation invitation = invitationRepository.findByTokenHash(sha256(request.token()))
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found or invalid."));

        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new IllegalStateException("This invitation is no longer pending.");
        }
        LocalDateTime now = LocalDateTime.now();
        if (invitation.getExpiresAt().isBefore(now)) {
            invitationRepository.markExpiredIfPastExpiry(
                    invitation.getId(), InvitationStatus.PENDING, InvitationStatus.EXPIRED, now);
            throw new IllegalStateException("This invitation has expired.");
        }
        if (!invitation.getInvitedEmail().equalsIgnoreCase(invitedUser.getEmail())) {
            throw new AccessDeniedException("This invitation belongs to a different email address.");
        }

        Long companyId = invitation.getCompany().getId();
        if (membershipRepository.existsByUserIdAndCompanyId(invitedUser.getId(), companyId)) {
            throw new IllegalStateException("You already have a membership in this company.");
        }

        CompanyMembership membership = new CompanyMembership();
        membership.setUser(invitedUser);
        membership.setCompany(invitation.getCompany());
        membership.setRole(CompanyRole.MEMBER);
        membership.setStatus(MembershipStatus.ACTIVE);
        membership.setBusinessRole(invitation.getBusinessRole());
        membership.setDataScopeType(invitation.getDataScopeType());
        membership.setDataScopeId(invitation.getDataScopeId());
        membership.setObjectDataScope(invitation.getObjectDataScope());
        membership.setAdministrativeCapabilities(invitation.getAdministrativeCapabilities());
        membership.setTemporaryAccessStartsAt(invitation.getTemporaryAccessStartsAt());
        membership.setTemporaryAccessEndsAt(invitation.getTemporaryAccessEndsAt());
        membershipRepository.save(membership);

        invitation.setAcceptedBy(invitedUser);
        invitation.setAcceptedAt(LocalDateTime.now());
        invitation.setStatus(InvitationStatus.ACCEPTED);
    }

    private void expireOldPendingInvitations(Long companyId) {
        LocalDateTime now = LocalDateTime.now();
        invitationRepository.findByCompanyIdOrderByCreatedAtDesc(companyId).stream()
                .filter(item -> item.getStatus() == InvitationStatus.PENDING)
                .filter(item -> item.getExpiresAt().isBefore(now))
                .forEach(item -> item.setStatus(InvitationStatus.EXPIRED));
    }

    private void requireInviteManagementRole(Long userId, Long companyId) {
        CompanyMembership membership = membershipRepository
                .findByUserIdAndCompanyIdAndStatus(userId, companyId, MembershipStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found."));
        if (membership.getRole() != CompanyRole.OWNER && membership.getRole() != CompanyRole.ADMIN) {
            throw new AccessDeniedException("You cannot manage invitations for this company.");
        }
    }

    private InvitationResponse toResponse(CompanyInvitation item) {
        return new InvitationResponse(item.getId(), item.getCompany().getId(),
                item.getInvitedEmail(), item.getBusinessRole().name(),
                item.getDataScopeType().name(), item.getStatus().name(),
                item.getExpiresAt());
    }

    private String generateToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to secure invitation token.", exception);
        }
    }

    private String defaultJson(String value) {
        return value == null || value.isBlank() ? "[]" : value;
    }
}
