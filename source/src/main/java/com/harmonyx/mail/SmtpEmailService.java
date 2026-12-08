package com.harmonyx.mail;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Real delivery path, used once actual SMTP credentials are supplied in
 * application.properties (harmonyx.mail.mode=smtp). See LoggingEmailService
 * for the default that this project boots with.
 */
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "harmonyx.mail.mode", havingValue = "smtp")
public class SmtpEmailService implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${harmonyx.mail.from}")
    private String fromAddress;

    @Override
    public void sendVerificationEmail(String toEmail, String recipientName, String verificationLink) {
        send(toEmail, "Verify your HarmonyX account",
                "Hi " + recipientName + ",\n\nWelcome to HarmonyX! Confirm your listener account by opening:\n"
                        + verificationLink + "\n\nThis link expires in 30 minutes.");
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String recipientName, String resetLink) {
        send(toEmail, "Reset your HarmonyX password",
                "Hi " + recipientName + ",\n\nOpen this link to choose a new password:\n" + resetLink
                        + "\n\nIf you did not request this, you can ignore this email.");
    }

    @Override
    public void sendNotification(String toEmail, String subject, String body) {
        send(toEmail, subject, body);
    }

    private void send(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }
}
