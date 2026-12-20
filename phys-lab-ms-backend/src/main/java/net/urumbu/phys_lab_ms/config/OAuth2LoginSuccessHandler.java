package net.urumbu.phys_lab_ms.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.urumbu.phys_lab_ms.dto.LoginResponse;
import net.urumbu.phys_lab_ms.entity.Staff;
import net.urumbu.phys_lab_ms.entity.Student;
import net.urumbu.phys_lab_ms.entity.Teacher;
import net.urumbu.phys_lab_ms.entity.UserCalendarToken;
import net.urumbu.phys_lab_ms.repository.StaffRepository;
import net.urumbu.phys_lab_ms.repository.StudentRepository;
import net.urumbu.phys_lab_ms.repository.TeacherRepository;
import net.urumbu.phys_lab_ms.repository.UserCalendarTokenRepository;
import net.urumbu.phys_lab_ms.service.JwtService;
import net.urumbu.phys_lab_ms.service.OAuth2CodeStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final StaffRepository staffRepository;
    private final UserCalendarTokenRepository calendarTokenRepository;
    private final OAuth2AuthorizedClientService authorizedClientService;
    private final JwtService jwtService;
    private final OAuth2CodeStore oAuth2CodeStore;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = (String) oAuth2User.getAttribute("email");
        String name = (String) oAuth2User.getAttribute("name");
        Boolean emailVerified = oAuth2User.getAttribute("email_verified");

        // Check if email is null or unverified
        if (email == null || email.isEmpty() || !Boolean.TRUE.equals(emailVerified)) {
            String errorUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/login")
                .queryParam("error", "unverified_email")
                .queryParam("message", "A verified Google email is required.")
                .build().toUriString();
            getRedirectStrategy().sendRedirect(request, response, errorUrl);
            return;
        }

        // Normalize email for case-insensitive matching
        String normalizedEmail = email.toLowerCase();

        // Try to find user in database by email
        String role = null;
        Long userId = null;

        // Check if student
        Optional<Student> student = studentRepository.findByStudentEmail(normalizedEmail)
            .or(() -> studentRepository.findByStudentEmail(email));
        if (student.isPresent()) {
            role = "student";
            userId = student.get().getStudentId();
        }

        // Check if teacher
        if (role == null) {
                Optional<Teacher> teacher = teacherRepository.findByTeacherEmail(normalizedEmail)
                    .or(() -> teacherRepository.findByTeacherEmail(email));
            if (teacher.isPresent()) {
                role = "teacher";
                userId = teacher.get().getTeacherId();
            }
        }

        // Check if staff
        if (role == null) {
                Optional<Staff> staff = staffRepository.findByStaffEmail(normalizedEmail)
                    .or(() -> staffRepository.findByStaffEmail(email));
            if (staff.isPresent()) {
                role = "staff";
                userId = staff.get().getStaffId();
            }
        }

        // If no user found, redirect to error page
        if (role == null || userId == null) {
            String errorUrl = UriComponentsBuilder.fromUriString("http://localhost:5173/login")
                .queryParam("error", "no_account")
                .queryParam("message", "Access denied. Please sign in with your RVCE organization account.")
                .build().toUriString();
            getRedirectStrategy().sendRedirect(request, response, errorUrl);
            return;
        }

        // Generate JWT and store short-lived one-time code (no JWT in query string)
        String token = jwtService.generateToken(userId, role, normalizedEmail, name);
        LoginResponse loginResponse = LoginResponse.builder()
                .token(token)
                .role(role)
                .id(userId)
                .name(name)
                .email(normalizedEmail)
                .build();
        String code = oAuth2CodeStore.createCode(loginResponse);

        // Store OAuth tokens for Calendar API access
        try {
            OAuth2AuthorizedClient authorizedClient = authorizedClientService.loadAuthorizedClient(
                "google",
                authentication.getName()
            );
            
            if (authorizedClient != null && authorizedClient.getAccessToken() != null) {
                String accessToken = authorizedClient.getAccessToken().getTokenValue();
                String refreshToken = authorizedClient.getRefreshToken() != null ? 
                    authorizedClient.getRefreshToken().getTokenValue() : null;
                LocalDateTime expiresAt = authorizedClient.getAccessToken().getExpiresAt() != null ?
                    LocalDateTime.ofInstant(authorizedClient.getAccessToken().getExpiresAt(), 
                        java.time.ZoneId.systemDefault()) : LocalDateTime.now().plusHours(1);

                // Save or update token
                UserCalendarToken calendarToken = calendarTokenRepository
                    .findByUserIdAndRole(userId, role)
                    .orElse(UserCalendarToken.builder()
                        .userId(userId)
                        .role(role)
                        .email(email)
                        .createdAt(LocalDateTime.now())
                        .build());

                calendarToken.setAccessToken(accessToken);
                calendarToken.setRefreshToken(refreshToken);
                calendarToken.setExpiresAt(expiresAt);
                calendarToken.setUpdatedAt(LocalDateTime.now());
                
                calendarTokenRepository.save(calendarToken);
            }
        } catch (Exception e) {
            // Log but don't fail login if token storage fails
            log.warn("Failed to store OAuth calendar tokens: {}", e.getMessage());
        }

        // Redirect to frontend with short-lived one-time code (no JWT in query string)
        String redirectUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/oauth2/callback")
            .queryParam("code", code)
            .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }
}
