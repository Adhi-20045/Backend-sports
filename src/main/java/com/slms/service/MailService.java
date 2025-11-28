package com.slms.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MailService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:notifications@sports-league.local}")
    private String fromAddress;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendBaseUrl;

    public void sendPasswordResetEmail(String recipient, String username, String token) {
        String resetUrl = frontendBaseUrl.replaceAll("/$", "") + "/reset-password/" + token;
        String subject = "Reset your Sports League password";
        String body = "Hi " + username + ",\n\n" +
                "We received a request to reset your Sports League Management System password. " +
                "Use the link below to set a new password. This link expires soon." +
                "\n\n" + resetUrl + "\n\n" +
                "If you did not request this, you can safely ignore this email.";

        if (mailSender != null) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(fromAddress);
                message.setTo(recipient);
                message.setSubject(subject);
                message.setText(body);
                mailSender.send(message);
                LOGGER.info("Password reset email sent to {}", recipient);
                return;
            } catch (Exception ex) {
                LOGGER.warn("Failed to send password reset email to {}. Falling back to log-only notification.", recipient, ex);
            }
        }

        LOGGER.info("[PASSWORD RESET EMAIL] To: {} | Link: {}", recipient, resetUrl);
    }
}
