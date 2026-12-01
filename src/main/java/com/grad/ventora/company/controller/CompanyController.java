package com.grad.ventora.company.controller;

import com.grad.ventora.company.service.ICompanyService;
import com.grad.ventora.dto.CompanyProfileRequest;
import com.grad.ventora.dto.CompanyProfileResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final ICompanyService companyService;

    /**
     * Creates a company for the authenticated user and assigns OWNER membership.
     */
    @PostMapping("/onboarding")
    @ResponseStatus(HttpStatus.CREATED)
    public CompanyProfileResponse onboardCompany(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CompanyProfileRequest request
    ) {
        return companyService.createCompanyForCurrentUser(request, jwt);
    }

    @PostMapping("/admin")
    @ResponseStatus(HttpStatus.CREATED)
    public CompanyProfileResponse createDraft(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CompanyProfileRequest request
    ) {
        return companyService.createDraft(request, jwt);
    }

    @GetMapping("/{companyId}")
    public CompanyProfileResponse getCompanyById(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return companyService.getCompanyById(companyId, jwt);
    }

    @PutMapping("/{companyId}/admin")
    public CompanyProfileResponse updateDraft(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CompanyProfileRequest request
    ) {
        return companyService.updateDraft(companyId, request, jwt);
    }

    @GetMapping("/admin")
    public List<CompanyProfileResponse> getAllCompanies(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return companyService.getAllCompanies(jwt);
    }
}
