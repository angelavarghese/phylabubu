package net.urumbu.phys_lab_ms.service.impl;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.urumbu.phys_lab_ms.service.EmailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Profile("!dev")
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final ObjectProvider<JavaMailSender> emailSenderProvider;

    @Value("${app.mail.from:}")
    private String mailFrom;

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Override
    public void sendSimpleMessage(String to, String subject, String text) {
        if (mailHost.isBlank() || mailFrom.isBlank()
                || mailUsername.isBlank() || mailPassword.isBlank()) {
            log.error("Cannot send email: SMTP configuration is incomplete. Set the SMTP host, "
                    + "username, password, and MAIL_FROM.");
            throw new IllegalStateException("Email delivery is unavailable because SMTP is not configured");
        }

        JavaMailSender emailSender = emailSenderProvider.getIfAvailable();
        if (emailSender == null) {
            log.error("Cannot send email: no JavaMailSender is configured.");
            throw new IllegalStateException("Email delivery is unavailable because SMTP is not configured");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        try {
            emailSender.send(message);
        } catch (MailException exception) {
            log.error("Failed to send email to {} through the configured SMTP server.", to, exception);
            throw new IllegalStateException("Failed to send email through the configured SMTP server", exception);
        }
    }
}