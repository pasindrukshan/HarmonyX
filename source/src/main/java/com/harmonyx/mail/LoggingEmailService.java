package com.harmonyx.mail;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * Default mail "sender" so the whole registration/verification flow (UC-01)
 * is runnable out of the box without real SMTP credentials: it just prints
 * the link to the application log. Switch harmonyx.mail.mode=smtp once real
 * mail credentials are added to application.properties to use SmtpEmailService
 * instead.
 */
@Service
@Slf4j
@ConditionalOnProperty(name = "harmonyx.mail.mode", havingValue = "log", matchIfMissing = true)
public class LoggingEmailService implements EmailService {

    @Override
    public void sendVerificationEmail(String toEmail, String recipientName, String verificationLink) {
        log.info("[MOCK EMAIL] Verification link for {} <{}>: {}", recipientName, toEmail, verificationLink);
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String recipientName, String resetLink) {
        log.info("[MOCK EMAIL] Password reset link for {} <{}>: {}", recipientName, toEmail, resetLink);
    }

    @Override
    public void sendNotification(String toEmail, String subject, String body) {
        log.info("[MOCK EMAIL] To {} | Subject: {} | Body: {}", toEmail, subject, body);
    }
}
