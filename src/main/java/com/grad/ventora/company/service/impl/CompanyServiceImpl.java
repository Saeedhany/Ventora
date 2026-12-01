package com.grad.ventora.company.service.impl;

import com.grad.ventora.company.service.ICompanyService;
import com.grad.ventora.dto.CompanyProfileRequest;
import com.grad.ventora.dto.CompanyProfileResponse;
import com.grad.ventora.entity.AppUser;
import com.grad.ventora.entity.Company;
import com.grad.ventora.entity.CompanyMembership;
import com.grad.ventora.entity.CompanyProfileStatus;
import com.grad.ventora.entity.CompanyRole;
import com.grad.ventora.entity.MembershipStatus;
import com.grad.ventora.exception.exceptions.ResourceNotFoundException;
import com.grad.ventora.repository.CompanyMembershipRepository;
import com.grad.ventora.repository.CompanyRepository;
import com.grad.ventora.user.service.AppUserService;
import com.grad.ventora.security.SystemRoleAuthorizationService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CompanyServiceImpl implements ICompanyService {

    private final CompanyRepository companyRepository;
    private final CompanyMembershipRepository companyMembershipRepository;
    private final AppUserService appUserService;
    private final SystemRoleAuthorizationService systemRoleAuthorizationService;

    @Override
    public CompanyProfileResponse createDraft(CompanyProfileRequest request, Jwt jwt) {
        systemRoleAuthorizationService.requireSystemAdmin(jwt);
        Company company = new Company();

        applyRequest(company, request);

        company.setProfileStatus(CompanyProfileStatus.DRAFT);

        Company savedCompany = companyRepository.save(company);

        return toResponse(savedCompany);
    }

    /**
     * Creates the company and its owner's membership atomically.
     * The authenticated JWT subject is used to resolve the Ventora user;
     * clients cannot choose the owner or assign themselves a role.
     */
    @Override
    public CompanyProfileResponse createCompanyForCurrentUser(
            CompanyProfileRequest request,
            Jwt jwt
    ) {
        if (request.companyName() == null || request.companyName().isBlank()) {
            throw new IllegalArgumentException("Company name is required.");
        }

        AppUser owner = appUserService.synchronizeFrom(jwt);

        Company company = new Company();
        applyRequest(company, request);
        company.setProfileStatus(CompanyProfileStatus.DRAFT);

        Company savedCompany = companyRepository.save(company);

        CompanyMembership membership = new CompanyMembership();
        membership.setUser(owner);
        membership.setCompany(savedCompany);
        membership.setRole(CompanyRole.OWNER);
        membership.setStatus(MembershipStatus.ACTIVE);
        companyMembershipRepository.save(membership);

        return toResponse(savedCompany);
    }

    /**
     * Returns a company profile only when the authenticated user has
     * an ACTIVE membership in that company. A 404 is returned for both
     * missing companies and companies the user cannot access.
     */
    @Override
    public CompanyProfileResponse getCompanyById(Long companyId, Jwt jwt) {
        AppUser currentUser = appUserService.synchronizeFrom(jwt);

        boolean hasActiveMembership = companyMembershipRepository
                .findByUserIdAndCompanyIdAndStatus(
                        currentUser.getId(),
                        companyId,
                        MembershipStatus.ACTIVE
                )
                .isPresent();

        if (!hasActiveMembership) {
            throw new ResourceNotFoundException("Company not found.");
        }

        Company company = findCompanyOrThrow(companyId);

        return toResponse(company);
    }

    @Override
    public CompanyProfileResponse updateDraft(
            Long companyId,
            CompanyProfileRequest request,
            Jwt jwt
    ) {
        AppUser currentUser = appUserService.synchronizeFrom(jwt);

        CompanyMembership membership = companyMembershipRepository
                .findByUserIdAndCompanyIdAndStatus(
                        currentUser.getId(),
                        companyId,
                        MembershipStatus.ACTIVE
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Company not found."
                ));

        if (membership.getRole() != CompanyRole.OWNER
                && membership.getRole() != CompanyRole.ADMIN) {
            throw new AccessDeniedException(
                    "You do not have permission to update this company."
            );
        }

        Company company = findCompanyOrThrow(companyId);

        if (company.getProfileStatus() != CompanyProfileStatus.DRAFT) {
            throw new IllegalStateException(
                    "Only draft companies can be updated."
            );
        }

        applyRequest(company, request);

        Company updatedCompany = companyRepository.save(company);

        return toResponse(updatedCompany);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyProfileResponse> getAllCompanies(Jwt jwt) {
        systemRoleAuthorizationService.requireSystemAdmin(jwt);
        return companyRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Company findCompanyOrThrow(Long companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Company not found with id: " + companyId
                ));
    }

    private void applyRequest(
            Company company,
            CompanyProfileRequest request
    ) {
        if (request.companyName() != null) {
            company.setCompanyName(request.companyName());
        }

        if (request.legalName() != null) {
            company.setLegalName(request.legalName());
        }

        if (request.industry() != null) {
            company.setIndustry(request.industry());
        }

        if (request.companySize() != null) {
            company.setCompanySize(request.companySize());
        }

        if (request.foundedYear() != null) {
            company.setFoundedYear(request.foundedYear());
        }

        if (request.website() != null) {
            company.setWebsite(request.website());
        }

        if (request.headquartersCountry() != null) {
            company.setHeadquartersCountry(
                    request.headquartersCountry()
            );
        }

        if (request.headquartersCity() != null) {
            company.setHeadquartersCity(
                    request.headquartersCity()
            );
        }

        if (request.businessDescription() != null) {
            company.setBusinessDescription(
                    request.businessDescription()
            );
        }

        if (request.companyLogoUrl() != null) {
            company.setCompanyLogoUrl(request.companyLogoUrl());
        }

        if (request.legalEntityType() != null) {
            company.setLegalEntityType(request.legalEntityType());
        }

        if (request.countryOfIncorporation() != null) {
            company.setCountryOfIncorporation(
                    request.countryOfIncorporation()
            );
        }

        if (request.mainBusinessDomain() != null) {
            company.setMainBusinessDomain(
                    request.mainBusinessDomain()
            );
        }

        if (request.primaryBusinessModel() != null) {
            company.setPrimaryBusinessModel(
                    request.primaryBusinessModel()
            );
        }

        if (request.organizationModel() != null) {
            company.setOrganizationModel(request.organizationModel());
        }

        company.setLinkedInUrl(request.linkedInUrl());
        company.setTwitterUrl(request.twitterUrl());
        company.setYouTubeUrl(request.youTubeUrl());
    }

    private CompanyProfileResponse toResponse(Company company) {
        return new CompanyProfileResponse(
                company.getId(),
                company.getCompanyName(),
                company.getLegalName(),
                company.getIndustry(),
                company.getCompanySize(),
                company.getFoundedYear(),
                company.getWebsite(),
                company.getHeadquartersCountry(),
                company.getHeadquartersCity(),
                company.getBusinessDescription(),
                company.getCompanyLogoUrl(),
                company.getLegalEntityType(),
                company.getCountryOfIncorporation(),
                company.getMainBusinessDomain(),
                company.getPrimaryBusinessModel(),
                company.getProfileStatus(),
                company.getCreatedAt(),
                company.getUpdatedAt(),
                company.getOrganizationModel(),
                company.getLinkedInUrl(),
                company.getTwitterUrl(),
                company.getYouTubeUrl()
        );
    }
}
