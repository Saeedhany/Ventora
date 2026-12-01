package com.grad.ventora.company.controller;

import com.grad.ventora.company.service.CompanyInvitationService;
import com.grad.ventora.dto.AcceptInvitationRequest;
import com.grad.ventora.dto.CreateInvitationRequest;
import com.grad.ventora.dto.InvitationPreviewResponse;
import com.grad.ventora.dto.InvitationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CompanyInvitationController {
    private final CompanyInvitationService invitationService;

    @PostMapping("/api/v1/companies/{companyId}/invitations")
    @ResponseStatus(HttpStatus.CREATED)
    public InvitationResponse create(
            @PathVariable Long companyId,
            @Valid @RequestBody CreateInvitationRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return invitationService.create(companyId, request, jwt);
    }

    @GetMapping("/api/v1/companies/{companyId}/invitations")
    public List<InvitationResponse> list(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt) {
        return invitationService.list(companyId, jwt);
    }

    @DeleteMapping("/api/v1/companies/{companyId}/invitations/{invitationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(
            @PathVariable Long companyId,
            @PathVariable Long invitationId,
            @AuthenticationPrincipal Jwt jwt) {
        invitationService.revoke(companyId, invitationId, jwt);
    }

    @GetMapping("/api/v1/invitations/validate")
    public InvitationPreviewResponse preview(@RequestParam String token) {
        return invitationService.preview(token);
    }

    @PostMapping("/api/v1/invitations/accept")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void accept(
            @Valid @RequestBody AcceptInvitationRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        invitationService.accept(request, jwt);
    }
}
