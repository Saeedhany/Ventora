package com.grad.ventora.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "company_invitations",
        indexes = {
                @Index(name = "idx_company_invitation_company_status", columnList = "company_id,status"),
                @Index(name = "idx_company_invitation_email", columnList = "invited_email"),
                @Index(name = "idx_company_invitation_expiry", columnList = "expires_at")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class CompanyInvitation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "invited_email", nullable = false, length = 255)
    private String invitedEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "business_role", nullable = false, length = 40)
    private BusinessRole businessRole;

    @Enumerated(EnumType.STRING)
    @Column(name = "data_scope_type", nullable = false, length = 30)
    private DataScopeType dataScopeType;

    @Column(name = "data_scope_id")
    private Long dataScopeId;

    @Column(name = "object_data_scope", nullable = false, columnDefinition = "json")
    private String objectDataScope;

    @Column(name = "administrative_capabilities", nullable = false, columnDefinition = "json")
    private String administrativeCapabilities;

    @Column(name = "invitation_message", length = 2000)
    private String invitationMessage;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InvitationStatus status = InvitationStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invited_by_user_id", nullable = false)
    private AppUser invitedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "accepted_by_user_id")
    private AppUser acceptedBy;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "temporary_access_starts_at")
    private LocalDateTime temporaryAccessStartsAt;

    @Column(name = "temporary_access_ends_at")
    private LocalDateTime temporaryAccessEndsAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
