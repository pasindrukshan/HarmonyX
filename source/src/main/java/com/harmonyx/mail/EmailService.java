package com.harmonyx.mail;

public interface EmailService {

    void sendVerificationEmail(String toEmail, String recipientName, String verificationLink);

    void sendPasswordResetEmail(String toEmail, String recipientName, String resetLink);

    void sendNotification(String toEmail, String subject, String body);
}
