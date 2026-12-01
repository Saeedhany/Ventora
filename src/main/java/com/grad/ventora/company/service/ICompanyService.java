package com.grad.ventora.company.service;

import com.grad.ventora.dto.CompanyProfileRequest;
import com.grad.ventora.dto.CompanyProfileResponse;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

public interface ICompanyService {

    CompanyProfileResponse createDraft(CompanyProfileRequest request, Jwt jwt);

    CompanyProfileResponse createCompanyForCurrentUser(
            CompanyProfileRequest request,
            Jwt jwt
    );

    CompanyProfileResponse getCompanyById(Long companyId, Jwt jwt);

    CompanyProfileResponse updateDraft(
            Long companyId,
            CompanyProfileRequest request,
            Jwt jwt
    );

    List<CompanyProfileResponse> getAllCompanies(Jwt jwt);
}
