package net.urumbu.phys_lab_ms.service;

import net.urumbu.phys_lab_ms.dto.LoginResponse;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OAuth2CodeStore {

    private static final long TTL_SECONDS = 60;

    private record Entry(LoginResponse response, Instant expiresAt) {}

    private final Map<String, Entry> store = new ConcurrentHashMap<>();

    public String createCode(LoginResponse response) {
        cleanupExpired();
        String code = UUID.randomUUID().toString();
        store.put(code, new Entry(response, Instant.now().plusSeconds(TTL_SECONDS)));
        return code;
    }

    public LoginResponse exchange(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Invalid or expired OAuth2 code");
        }
        Entry entry = store.remove(code);
        if (entry == null || Instant.now().isAfter(entry.expiresAt())) {
            throw new IllegalArgumentException("Invalid or expired OAuth2 code");
        }
        return entry.response();
    }

    private void cleanupExpired() {
        Instant now = Instant.now();
        store.entrySet().removeIf(e -> now.isAfter(e.getValue().expiresAt()));
    }
}
