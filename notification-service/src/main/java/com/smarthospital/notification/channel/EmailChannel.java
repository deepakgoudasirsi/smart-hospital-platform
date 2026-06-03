package com.smarthospital.notification.channel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailChannel implements NotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(EmailChannel.class);
    private final JavaMailSender mailSender;

    public EmailChannel(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public String getType() {
        return "EMAIL";
    }

    @Override
    public void send(String recipient, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(recipient);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to {}", recipient);
        } catch (Exception e) {
            log.warn("Email delivery failed for {}: {}", recipient, e.getMessage());
            log.info("[EMAIL FALLBACK] To: {} | Subject: {} | Body: {}", recipient, subject, body);
        }
    }
}
