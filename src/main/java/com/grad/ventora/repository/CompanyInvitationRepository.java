package com.grad.ventora.repository;

import com.grad.ventora.entity.CompanyInvitation;
import com.grad.ventora.entity.InvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import java.util.List;
import java.util.Optional;

public interface CompanyInvitationRepository extends JpaRepository<CompanyInvitation, Long> {

    Optional<CompanyInvitation> findByTokenHash(String tokenHash);

    List<CompanyInvitation> findByCompanyIdOrderByCreatedAtDesc(Long companyId);

    @Modifying
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Query(
            "update CompanyInvitation invitation " +
            "set invitation.status = :expiredStatus " +
            "where invitation.id = :invitationId " +
            "and invitation.status = :pendingStatus " +
            "and invitation.expiresAt < :now"
    )
    int markExpiredIfPastExpiry(
            @Param("invitationId") Long invitationId,
            @Param("pendingStatus") InvitationStatus pendingStatus,
            @Param("expiredStatus") InvitationStatus expiredStatus,
            @Param("now") LocalDateTime now
    );

    boolean existsByCompanyIdAndInvitedEmailIgnoreCaseAndStatus(
            Long companyId,
            String invitedEmail,
            InvitationStatus status
    );
}
