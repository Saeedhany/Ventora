package com.grad.ventora.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "company_memberships",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_membership_user_company",
                columnNames = {"user_id", "company_id"}
        ),
        indexes = {
                @Index(name = "idx_membership_user", columnList = "user_id"),
                @Index(name = "idx_membership_company", columnList = "company_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class CompanyMembership {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CompanyRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MembershipStatus status = MembershipStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(name = "business_role", length = 40)
    private BusinessRole businessRole;

    @Enumerated(EnumType.STRING)
    @Column(name = "data_scope_type", length = 30)
    private DataScopeType dataScopeType;

    @Column(name = "data_scope_id")
    private Long dataScopeId;

    @Column(name = "object_data_scope", columnDefinition = "json")
    private String objectDataScope;

    @Column(name = "administrative_capabilities", columnDefinition = "json")
    private String administrativeCapabilities;

    @Column(name = "temporary_access_starts_at")
    private LocalDateTime temporaryAccessStartsAt;

    @Column(name = "temporary_access_ends_at")
    private LocalDateTime temporaryAccessEndsAt;

    @Column(name = "job_title", length = 150)
    private String jobTitle;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        joinedAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
