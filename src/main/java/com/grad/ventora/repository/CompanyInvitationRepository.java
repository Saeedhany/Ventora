package com.grad.ventora.repository;

import com.grad.ventora.entity.CompanyInvitation;
import com.grad.ventora.entity.InvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompanyInvitationRepository extends JpaRepository<CompanyInvitation, Long> {

    Optional<CompanyInvitation> findByTokenHash(String tokenHash);

    List<CompanyInvitation> findByCompanyIdOrderByCreatedAtDesc(Long companyId);

    boolean existsByCompanyIdAndInvitedEmailIgnoreCaseAndStatus(
            Long companyId,
            String invitedEmail,
            InvitationStatus status
    );
}
