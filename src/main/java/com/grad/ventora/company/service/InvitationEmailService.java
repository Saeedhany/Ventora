package com.grad.ventora.company.service;

import com.grad.ventora.entity.CompanyInvitation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InvitationEmailService {
    private final JavaMailSender mailSender;

    @Value("${ventora.frontend.base-url}")
    private String frontendBaseUrl;

    @Value("${ventora.mail.from:}")
    private String fromAddress;

    public void sendInvitation(CompanyInvitation invitation, String rawToken) {
        String baseUrl = frontendBaseUrl.replaceAll("/+$", "");
        String invitationUrl = baseUrl + "/invitations/accept?token=" + rawToken;
        String companyName = invitation.getCompany().getCompanyName();

        SimpleMailMessage message = new SimpleMailMessage();
        if (fromAddress != null && !fromAddress.isBlank()) {
            message.setFrom(fromAddress);
        }
        message.setTo(invitation.getInvitedEmail());
        message.setSubject("You're invited to join " + companyName + " on Ventora");
        message.setText("""
                Hello,

                You have been invited to join %s on Ventora.

                Business role: %s

                %s

                Accept your invitation using this secure link:
                %s

                This invitation expires on %s.
                If you were not expecting this invitation, you can ignore this email.

                The Ventora Team
                """.formatted(
                companyName,
                invitation.getBusinessRole().name(),
                invitation.getInvitationMessage() == null ? "" : invitation.getInvitationMessage(),
                invitationUrl,
                invitation.getExpiresAt()
        ));

        mailSender.send(message);
    }
}
