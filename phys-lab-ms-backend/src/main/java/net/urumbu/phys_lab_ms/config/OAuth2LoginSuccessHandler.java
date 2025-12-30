package net.urumbu.phys_lab_ms.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import net.urumbu.phys_lab_ms.entity.Staff;
import net.urumbu.phys_lab_ms.entity.Student;
import net.urumbu.phys_lab_ms.entity.Teacher;
import net.urumbu.phys_lab_ms.repository.StaffRepository;
import net.urumbu.phys_lab_ms.repository.StudentRepository;
import net.urumbu.phys_lab_ms.repository.TeacherRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Base64;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final StaffRepository staffRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = (String) oAuth2User.getAttribute("email");
        String name = (String) oAuth2User.getAttribute("name");

        // Check if email is null
        if (email == null || email.isEmpty()) {
            String errorUrl = UriComponentsBuilder.fromUriString("http://localhost:5173/login")
                .queryParam("error", "no_email")
                .queryParam("message", "Email not provided by Google.")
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

        // Generate token
        String tokenData = role + ":" + userId;
        String token = Base64.getEncoder().encodeToString(tokenData.getBytes());

        // Redirect to frontend with token and user info
        String redirectUrl = UriComponentsBuilder.fromUriString("http://localhost:5173/oauth2/callback")
            .queryParam("token", token)
            .queryParam("role", role)
            .queryParam("id", userId)
            .queryParam("name", name)
            .queryParam("email", email)
            .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }
}
