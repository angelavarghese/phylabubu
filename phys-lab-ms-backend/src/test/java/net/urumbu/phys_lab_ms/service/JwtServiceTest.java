package net.urumbu.phys_lab_ms.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String VALID_SECRET = "0123456789abcdef0123456789abcdef"; // 32 bytes
    private static final String OTHER_SECRET = "fedcba9876543210fedcba9876543210"; // 32 bytes

    @Test
    void generateAndValidateToken_succeeds() {
        JwtService jwtService = new JwtService(VALID_SECRET, 60);
        jwtService.init();

        String token = jwtService.generateToken(42L, "student", "student@example.com", "Alice");
        Claims claims = jwtService.validateAndExtractClaims(token);

        assertEquals("42", claims.getSubject());
        assertEquals("student", claims.get("role", String.class));
        assertEquals("student@example.com", claims.get("email", String.class));
    }

    @Test
    void validateToken_expired_throwsExpiredJwtException() {
        JwtService jwtService = new JwtService(VALID_SECRET, -1);
        jwtService.init();

        String token = jwtService.generateToken(1L, "staff", "staff@example.com", "Admin");
        assertThrows(ExpiredJwtException.class, () -> jwtService.validateAndExtractClaims(token));
    }

    @Test
    void validateToken_tampered_throwsJwtException() {
        JwtService jwtService = new JwtService(VALID_SECRET, 60);
        jwtService.init();

        String token = jwtService.generateToken(1L, "student", "s@example.com", "Bob");
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertThrows(JwtException.class, () -> jwtService.validateAndExtractClaims(tampered));
    }

    @Test
    void validateToken_wrongSecret_throwsJwtException() {
        JwtService issuer = new JwtService(VALID_SECRET, 60);
        issuer.init();
        JwtService verifier = new JwtService(OTHER_SECRET, 60);
        verifier.init();

        String token = issuer.generateToken(1L, "teacher", "t@example.com", "Prof");
        assertThrows(JwtException.class, () -> verifier.validateAndExtractClaims(token));
    }
}
