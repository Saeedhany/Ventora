package com.grad.ventora.company.controller;

import com.grad.ventora.company.service.CompanyMembershipService;
import com.grad.ventora.dto.CompanyMembershipResponse;
import com.grad.ventora.dto.UpdateMembershipRoleRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/companies/{companyId}/members")
@RequiredArgsConstructor
public class CompanyMembershipController {
    private final CompanyMembershipService membershipService;

    @GetMapping
    public List<CompanyMembershipResponse> list(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt) {
        return membershipService.list(companyId, jwt);
    }

    @PatchMapping("/{membershipId}/role")
    public CompanyMembershipResponse updateRole(
            @PathVariable Long companyId,
            @PathVariable Long membershipId,
            @Valid @RequestBody UpdateMembershipRoleRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return membershipService.updateRole(companyId, membershipId, request, jwt);
    }

    @PostMapping("/{membershipId}/suspend")
    @ResponseStatus(HttpStatus.OK)
    public CompanyMembershipResponse suspend(
            @PathVariable Long companyId,
            @PathVariable Long membershipId,
            @AuthenticationPrincipal Jwt jwt) {
        return membershipService.suspend(companyId, membershipId, jwt);
    }

    @PostMapping("/{membershipId}/reactivate")
    public CompanyMembershipResponse reactivate(
            @PathVariable Long companyId,
            @PathVariable Long membershipId,
            @AuthenticationPrincipal Jwt jwt) {
        return membershipService.reactivate(companyId, membershipId, jwt);
    }
}
