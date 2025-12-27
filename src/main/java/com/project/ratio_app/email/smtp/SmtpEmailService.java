package com.project.ratio_app.email.smtp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.project.ratio_app.email.EmailService;
import com.project.ratio_app.model.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SmtpEmailService implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String from;

    @Async
    @Override
    public void sendAsync(User user, String message) {
        try {
            send(user.getEmail(), buildSubject(user.getUsername()), message);
        } catch (Exception ex) {
            log.error("Failed to send email to user {}", user.getId(), ex);
        }
    }

    private void send(String to, String subject, String body) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(from);
        mail.setTo(to);
        mail.setSubject(subject);
        mail.setText(body);
        mailSender.send(mail);
    }

    String buildSubject(String username) {
        return String.format("Ratio Alert Triggered for %s", username);
    }
}
