package net.urumbu.phys_lab_ms.service.impl;

import net.urumbu.phys_lab_ms.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Profile("dev")
public class DevEmailService implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(DevEmailService.class);
    private static final Pattern ACTIVATION_CODE = Pattern.compile("(?m)^([A-Za-z0-9_-]{43})$");

    @Override
    public void sendSimpleMessage(String to, String subject, String text) {
        Matcher matcher = ACTIVATION_CODE.matcher(text);
        if (matcher.find()) {
            log.info("DEV activation code for {}: {}", to, matcher.group(1));
        } else {
            log.info("DEV email to {} with subject '{}'.", to, subject);
        }
    }
}
