package net.urumbu.phys_lab_ms.controller;

import lombok.RequiredArgsConstructor;
import net.urumbu.phys_lab_ms.dto.LoginRequest;
import net.urumbu.phys_lab_ms.dto.LoginResponse;
import net.urumbu.phys_lab_ms.dto.SetPasswordRequest;
import net.urumbu.phys_lab_ms.dto.SetPasswordResponse;
import net.urumbu.phys_lab_ms.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            if ("PASSWORD_NOT_SET".equals(e.getMessage())) {
                return ResponseEntity.status(403).body(new ErrorResponse(
                    "PASSWORD_NOT_SET",
                    "Password not set. Please set your password first at /api/auth/set-password"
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
