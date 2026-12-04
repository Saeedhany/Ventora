package com.grad.ventora.repository;

import com.grad.ventora.entity.CompanyMembership;
import com.grad.ventora.entity.MembershipStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompanyMembershipRepository extends JpaRepository<CompanyMembership, Long> {

    List<CompanyMembership> findByUserId(Long userId);

    List<CompanyMembership> findByUserIdAndStatus(Long userId, MembershipStatus status);

    Optional<CompanyMembership> findByUserIdAndCompanyId(Long userId, Long companyId);

    Optional<CompanyMembership> findByUserIdAndCompanyIdAndStatus(
            Long userId,
            Long companyId,
            MembershipStatus status
    );

    boolean existsByUserIdAndCompanyId(Long userId, Long companyId);

    List<CompanyMembership> findByCompanyIdOrderByJoinedAtAsc(Long companyId);

    Optional<CompanyMembership> findByIdAndCompanyId(Long id, Long companyId);
}
