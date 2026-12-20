package net.urumbu.phys_lab_ms.service.impl;

import lombok.RequiredArgsConstructor;
import net.urumbu.phys_lab_ms.dto.*;
import net.urumbu.phys_lab_ms.entity.Staff;
import net.urumbu.phys_lab_ms.entity.Student;
import net.urumbu.phys_lab_ms.entity.Teacher;
import net.urumbu.phys_lab_ms.mapper.StaffMapper;
import net.urumbu.phys_lab_ms.mapper.StudentMapper;
import net.urumbu.phys_lab_ms.mapper.TeacherMapper;
import net.urumbu.phys_lab_ms.repository.StaffRepository;
import net.urumbu.phys_lab_ms.repository.StudentRepository;
import net.urumbu.phys_lab_ms.repository.TeacherRepository;
import net.urumbu.phys_lab_ms.service.AuthService;
import net.urumbu.phys_lab_ms.service.ActivationTokenService;
import net.urumbu.phys_lab_ms.service.JwtService;
import net.urumbu.phys_lab_ms.service.PasswordValidator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordValidator passwordValidator;
    private final JwtService jwtService;
    private final ActivationTokenService activationTokenService;

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCK_DURATION_SECONDS = 300; // 5 minutes
    private record FailedAttempt(int count, Instant lockedUntil) {}
    private final Map<String, FailedAttempt> loginAttempts = new ConcurrentHashMap<>();

    @Override
    public LoginResponse login(LoginRequest request) {
        if (request == null || request.getRole() == null) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        String role = request.getRole().toLowerCase();
        String attemptKey = role + ":" + (request.getUsername() != null ? request.getUsername().toLowerCase() : "");

        FailedAttempt attempt = loginAttempts.get(attemptKey);
        if (attempt != null && attempt.lockedUntil() != null) {
            if (Instant.now().isBefore(attempt.lockedUntil())) {
                throw new IllegalArgumentException("Too many failed login attempts. Please try again later.");
            }
            loginAttempts.remove(attemptKey);
        }

        try {
            LoginResponse response;
            switch (role) {
                case "student":
                    response = loginStudent(request);
                    break;
                case "teacher":
                    response = loginTeacher(request);
                    break;
                case "staff":
                    response = loginStaff(request);
                    break;
                default:
                    throw new IllegalArgumentException("Invalid credentials");
            }
            loginAttempts.remove(attemptKey);
            return response;
        } catch (IllegalArgumentException e) {
            if (!"PASSWORD_NOT_SET".equals(e.getMessage())) {
                recordFailedAttempt(attemptKey);
            }
            throw e;
        }
    }

    private void recordFailedAttempt(String key) {
        loginAttempts.compute(key, (k, existing) -> {
            int nextCount = (existing == null) ? 1 : existing.count() + 1;
            Instant lockedUntil = nextCount >= MAX_FAILED_ATTEMPTS
                    ? Instant.now().plusSeconds(LOCK_DURATION_SECONDS)
                    : null;
            return new FailedAttempt(nextCount, lockedUntil);
        });
    }

    private LoginResponse loginStudent(LoginRequest request) {
        Student student = studentRepository.findByStudentName(request.getUsername())
            .or(() -> studentRepository.findByStudentEmail(request.getUsername()))
            .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        // Check if password is not set (first login)
        if (student.getPassword() == null || student.getPassword().isEmpty()) {
            activationTokenService.sendActivationToken(
                    "student", student.getStudentId(), student.getStudentEmail(), student.getStudentName());
            throw new IllegalArgumentException("PASSWORD_NOT_SET");
        }

        if (!passwordEncoder.matches(request.getPassword(), student.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String token = jwtService.generateToken(student.getStudentId(), "student", student.getStudentEmail(), student.getStudentName());
        return LoginResponse.builder()
            .token(token)
            .role("student")
            .id(student.getStudentId())
            .name(student.getStudentName())
            .email(student.getStudentEmail())
            .build();
    }

    private LoginResponse loginTeacher(LoginRequest request) {
        Teacher teacher = teacherRepository.findByTeacherName(request.getUsername())
            .or(() -> teacherRepository.findByTeacherEmail(request.getUsername()))
            .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        // Check if password is not set (first login)
        if (teacher.getPassword() == null || teacher.getPassword().isEmpty()) {
            activationTokenService.sendActivationToken(
                    "teacher", teacher.getTeacherId(), teacher.getTeacherEmail(), teacher.getTeacherName());
            throw new IllegalArgumentException("PASSWORD_NOT_SET");
        }

        if (!passwordEncoder.matches(request.getPassword(), teacher.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String token = jwtService.generateToken(teacher.getTeacherId(), "teacher", teacher.getTeacherEmail(), teacher.getTeacherName());
        return LoginResponse.builder()
            .token(token)
            .role("teacher")
            .id(teacher.getTeacherId())
            .name(teacher.getTeacherName())
            .email(teacher.getTeacherEmail())
            .build();
    }

    private LoginResponse loginStaff(LoginRequest request) {
        Staff staff = staffRepository.findByStaffName(request.getUsername())
            .or(() -> staffRepository.findByStaffEmail(request.getUsername()))
            .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        // Check if password is not set (first login)
        if (staff.getPassword() == null || staff.getPassword().isEmpty()) {
            activationTokenService.sendActivationToken(
                    "staff", staff.getStaffId(), staff.getStaffEmail(), staff.getStaffName());
            throw new IllegalArgumentException("PASSWORD_NOT_SET");
        }

        if (!passwordEncoder.matches(request.getPassword(), staff.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String token = jwtService.generateToken(staff.getStaffId(), "staff", staff.getStaffEmail(), staff.getStaffName());
        return LoginResponse.builder()
            .token(token)
            .role("staff")
            .id(staff.getStaffId())
            .name(staff.getStaffName())
            .email(staff.getStaffEmail())
            .build();
    }

    @Override
    public void registerStudent(StudentDto studentDto) {
        if (studentDto.getPassword() == null || studentDto.getPassword().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }
        
        // Hash the password
        studentDto.setPassword(passwordEncoder.encode(studentDto.getPassword()));
        
        Student student = StudentMapper.mapToEntity(studentDto);
        studentRepository.save(student);
    }

    @Override
    public void registerTeacher(TeacherDto teacherDto) {
        if (teacherDto.getPassword() == null || teacherDto.getPassword().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }
        
        // Hash the password
        teacherDto.setPassword(passwordEncoder.encode(teacherDto.getPassword()));
        
        Teacher teacher = TeacherMapper.mapToEntity(teacherDto);
        teacherRepository.save(teacher);
    }

    @Override
    public void registerStaff(StaffDto staffDto) {
        if (staffDto.getPassword() == null || staffDto.getPassword().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }
        
        // Hash the password
        staffDto.setPassword(passwordEncoder.encode(staffDto.getPassword()));
        
        Staff staff = StaffMapper.mapToEntity(staffDto);
        staffRepository.save(staff);
    }

    @Override
    @Transactional
    public SetPasswordResponse setPasswordFirstTime(SetPasswordRequest request) {
        if (request == null) {
            return new SetPasswordResponse(false, "Invalid password request.");
        }
        if (request.getRole() == null || request.getUsername() == null) {
            return new SetPasswordResponse(false, "Username and role are required.");
        }
        String validationError = passwordValidator.validatePasswordWithUsername(
            request.getPassword(),
            request.getUsername()
        );
        if (validationError != null) {
            return new SetPasswordResponse(false, validationError);
        }
        String role = request.getRole().toLowerCase();

        try {
            switch (role) {
                case "student":
                    Student student = studentRepository.findByStudentName(request.getUsername())
                        .or(() -> studentRepository.findByStudentEmail(request.getUsername()))
                        .orElseThrow(() -> new IllegalArgumentException("Student not found"));
                    
                    SetPasswordResponse studentGate = checkPasswordChange(
                            "student", student.getStudentId(), student.getPassword(), request);
                    if (studentGate != null) return studentGate;
                    student.setPassword(passwordEncoder.encode(request.getPassword()));
                    studentRepository.save(student);
                    return new SetPasswordResponse(true, "Password set successfully. You can now login.");

                case "teacher":
                    Teacher teacher = teacherRepository.findByTeacherName(request.getUsername())
                        .or(() -> teacherRepository.findByTeacherEmail(request.getUsername()))
                        .orElseThrow(() -> new IllegalArgumentException("Teacher not found"));
                    
                    SetPasswordResponse teacherGate = checkPasswordChange(
                            "teacher", teacher.getTeacherId(), teacher.getPassword(), request);
                    if (teacherGate != null) return teacherGate;
                    teacher.setPassword(passwordEncoder.encode(request.getPassword()));
                    teacherRepository.save(teacher);
                    return new SetPasswordResponse(true, "Password set successfully. You can now login.");

                case "staff":
                    Staff staff = staffRepository.findByStaffName(request.getUsername())
                        .or(() -> staffRepository.findByStaffEmail(request.getUsername()))
                        .orElseThrow(() -> new IllegalArgumentException("Staff not found"));
                    
                    SetPasswordResponse staffGate = checkPasswordChange(
                            "staff", staff.getStaffId(), staff.getPassword(), request);
                    if (staffGate != null) return staffGate;
                    staff.setPassword(passwordEncoder.encode(request.getPassword()));
                    staffRepository.save(staff);
                    return new SetPasswordResponse(true, "Password set successfully. You can now login.");

                default:
                    return new SetPasswordResponse(false, "Invalid role");
            }
        } catch (IllegalArgumentException e) {
            return new SetPasswordResponse(false, e.getMessage());
        }
    }

    private SetPasswordResponse checkPasswordChange(
            String role,
            Long userId,
            String currentPassword,
            SetPasswordRequest request) {
        if (currentPassword != null && !currentPassword.isEmpty()) {
            if (request.getOldPassword() == null || request.getOldPassword().isEmpty()) {
                return new SetPasswordResponse(false, "Old password is required to update password.");
            }
            if (!passwordEncoder.matches(request.getOldPassword(), currentPassword)) {
                return new SetPasswordResponse(false, "Old password is incorrect.");
            }
            return null;
        }
        if (!activationTokenService.consume(request.getActivationToken(), role, userId)) {
            return new SetPasswordResponse(false, "A valid activation code is required to set the first password.");
        }
        return null;
    }
}
