package net.urumbu.phys_lab_ms.service;

import lombok.RequiredArgsConstructor;
import net.urumbu.phys_lab_ms.entity.ActivationToken;
import net.urumbu.phys_lab_ms.repository.ActivationTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ActivationTokenService {

    private static final Duration TOKEN_LIFETIME = Duration.ofHours(24);
    private static final Duration RESEND_COOLDOWN = Duration.ofMinutes(1);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final EmailService emailService;
    private final ActivationTokenRepository tokenRepository;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    @Transactional
    public synchronized void sendActivationToken(String role, Long userId, String email, String name) {
        if (role == null || userId == null || email == null || email.isBlank()) {
            throw new IllegalStateException("Account has no valid activation email address");
        }
        String normalizedRole = role.toLowerCase(Locale.ROOT);
        Instant now = Instant.now();
        ActivationToken current = tokenRepository
                .findTopByAccountRoleAndAccountIdAndExpiresAtAfterOrderByCreatedAtDesc(
                        normalizedRole, userId, now)
                .orElse(null);
        if (current != null && now.isBefore(current.getCreatedAt().plus(RESEND_COOLDOWN))) {
            return;
        }

        tokenRepository.deleteByAccountRoleAndAccountId(normalizedRole, userId);
        byte[] randomBytes = new byte[32];
        RANDOM.nextBytes(randomBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        String tokenHash = hash(token);
        tokenRepository.save(ActivationToken.builder()
                .tokenHash(tokenHash)
                .accountRole(normalizedRole)
                .accountId(userId)
                .createdAt(now)
                .expiresAt(now.plus(TOKEN_LIFETIME))
                .build());

        String subject = "Activate your Physics Lab account";
        String text = "Hello " + (name == null ? "" : name) + ",\n\n"
                + "Use this activation code to set your account password:\n\n"
                + token + "\n\n"
                + "This code expires in 24 hours. If you did not request it, you can ignore this email.\n\n"
                + "Open " + frontendUrl.replaceAll("/+$", "") + "/set-password and enter the code.";
        emailService.sendSimpleMessage(email, subject, text);
    }

    @Transactional
    public boolean consume(String token, String role, Long userId) {
        if (token == null || token.isBlank() || role == null || userId == null) {
            return false;
        }
        return tokenRepository.consumeIfValid(
                hash(token.trim()),
                role.toLowerCase(Locale.ROOT),
                userId,
                Instant.now()) == 1;
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }
}
