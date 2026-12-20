package net.urumbu.phys_lab_ms.controller;

import lombok.RequiredArgsConstructor;
import net.urumbu.phys_lab_ms.dto.LoginRequest;
import net.urumbu.phys_lab_ms.dto.LoginResponse;
import net.urumbu.phys_lab_ms.dto.SetPasswordRequest;
import net.urumbu.phys_lab_ms.dto.SetPasswordResponse;
import net.urumbu.phys_lab_ms.service.AuthService;
import net.urumbu.phys_lab_ms.service.OAuth2CodeStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final OAuth2CodeStore oAuth2CodeStore;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            if ("PASSWORD_NOT_SET".equals(e.getMessage())) {
                return ResponseEntity.status(403).body(new ErrorResponse(
                    "PASSWORD_NOT_SET",
                    "Your account needs activation. An activation code has been emailed to the address on file."
                ));
            }
            return ResponseEntity.status(401).body(new ErrorResponse("INVALID_CREDENTIALS", e.getMessage()));
        }
    }

    @PostMapping("/set-password")
    public ResponseEntity<SetPasswordResponse> setPassword(@RequestBody SetPasswordRequest request) {
        SetPasswordResponse response = authService.setPasswordFirstTime(request);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(400).body(response);
        }
    }

    @PostMapping("/oauth2/exchange")
    public ResponseEntity<?> exchangeOAuth2Code(@RequestBody java.util.Map<String, String> body) {
        String code = body != null ? body.get("code") : null;
        try {
            return ResponseEntity.ok(oAuth2CodeStore.exchange(code));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).body(new ErrorResponse("INVALID_CODE", e.getMessage()));
        }
    }

    @PostMapping("/register/student")
    public ResponseEntity<String> registerStudent(@RequestBody net.urumbu.phys_lab_ms.dto.StudentDto studentDto) {
        authService.registerStudent(studentDto);
        return ResponseEntity.ok("Student registered successfully");
    }

    @PostMapping("/register/teacher")
    public ResponseEntity<String> registerTeacher(@RequestBody net.urumbu.phys_lab_ms.dto.TeacherDto teacherDto) {
        authService.registerTeacher(teacherDto);
        return ResponseEntity.ok("Teacher registered successfully");
    }

    @PostMapping("/register/staff")
    public ResponseEntity<String> registerStaff(@RequestBody net.urumbu.phys_lab_ms.dto.StaffDto staffDto) {
        authService.registerStaff(staffDto);
        return ResponseEntity.ok("Staff registered successfully");
    }

    // Error response DTO
    record ErrorResponse(String code, String message) {}
}
