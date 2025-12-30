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
import net.urumbu.phys_lab_ms.service.PasswordValidator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Base64;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordValidator passwordValidator;

    @Override
    public LoginResponse login(LoginRequest request) {
        String role = request.getRole().toLowerCase();
        
        switch (role) {
            case "student":
                return loginStudent(request);
            case "teacher":
                return loginTeacher(request);
            case "staff":
                return loginStaff(request);
            default:
                throw new IllegalArgumentException("Invalid role: " + role);
        }
    }

    private LoginResponse loginStudent(LoginRequest request) {
        Student student = studentRepository.findByStudentName(request.getUsername())
            .or(() -> studentRepository.findByStudentEmail(request.getUsername()))
            .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        // Check if password is not set (first login)
        if (student.getPassword() == null || student.getPassword().isEmpty()) {
            throw new IllegalArgumentException("PASSWORD_NOT_SET");
        }

        if (!passwordEncoder.matches(request.getPassword(), student.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String token = generateToken("student", student.getStudentId());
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
            throw new IllegalArgumentException("PASSWORD_NOT_SET");
        }

        if (!passwordEncoder.matches(request.getPassword(), teacher.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String token = generateToken("teacher", teacher.getTeacherId());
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
            throw new IllegalArgumentException("PASSWORD_NOT_SET");
        }

        if (!passwordEncoder.matches(request.getPassword(), staff.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String token = generateToken("staff", staff.getStaffId());
        return LoginResponse.builder()
            .token(token)
            .role("staff")
            .id(staff.getStaffId())
            .name(staff.getStaffName())
            .email(staff.getStaffEmail())
            .build();
    }

    private String generateToken(String role, Long id) {
        String tokenData = role + ":" + id;
        return "Bearer " + Base64.getEncoder().encodeToString(tokenData.getBytes());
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
    public SetPasswordResponse setPasswordFirstTime(SetPasswordRequest request) {
        // Validate password format
        String validationError = passwordValidator.validatePasswordWithUsername(
            request.getPassword(), 
            request.getUsername()
        );
        
        if (validationError != null) {
            return new SetPasswordResponse(false, validationError);
        }

        String role = request.getRole().toLowerCase();
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        try {
            switch (role) {
                case "student":
                    Student student = studentRepository.findByStudentName(request.getUsername())
                        .or(() -> studentRepository.findByStudentEmail(request.getUsername()))
                        .orElseThrow(() -> new IllegalArgumentException("Student not found"));
                    
                    // If password exists, verify old password for reset
                    if (student.getPassword() != null && !student.getPassword().isEmpty()) {
                        if (request.getOldPassword() == null || request.getOldPassword().isEmpty()) {
                            return new SetPasswordResponse(false, "Old password is required to update password.");
                        }
                        if (!passwordEncoder.matches(request.getOldPassword(), student.getPassword())) {
                            return new SetPasswordResponse(false, "Old password is incorrect.");
                        }
                    }
                    
                    student.setPassword(hashedPassword);
                    studentRepository.save(student);
                    return new SetPasswordResponse(true, "Password set successfully. You can now login.");

                case "teacher":
                    Teacher teacher = teacherRepository.findByTeacherName(request.getUsername())
                        .or(() -> teacherRepository.findByTeacherEmail(request.getUsername()))
                        .orElseThrow(() -> new IllegalArgumentException("Teacher not found"));
                    
                    // If password exists, verify old password for reset
                    if (teacher.getPassword() != null && !teacher.getPassword().isEmpty()) {
                        if (request.getOldPassword() == null || request.getOldPassword().isEmpty()) {
                            return new SetPasswordResponse(false, "Old password is required to update password.");
                        }
                        if (!passwordEncoder.matches(request.getOldPassword(), teacher.getPassword())) {
                            return new SetPasswordResponse(false, "Old password is incorrect.");
                        }
                    }
                    
                    teacher.setPassword(hashedPassword);
                    teacherRepository.save(teacher);
                    return new SetPasswordResponse(true, "Password set successfully. You can now login.");

                case "staff":
                    Staff staff = staffRepository.findByStaffName(request.getUsername())
                        .or(() -> staffRepository.findByStaffEmail(request.getUsername()))
                        .orElseThrow(() -> new IllegalArgumentException("Staff not found"));
                    
                    // If password exists, verify old password for reset
                    if (staff.getPassword() != null && !staff.getPassword().isEmpty()) {
                        if (request.getOldPassword() == null || request.getOldPassword().isEmpty()) {
                            return new SetPasswordResponse(false, "Old password is required to update password.");
                        }
                        if (!passwordEncoder.matches(request.getOldPassword(), staff.getPassword())) {
                            return new SetPasswordResponse(false, "Old password is incorrect.");
                        }
                    }
                    
                    staff.setPassword(hashedPassword);
                    staffRepository.save(staff);
                    return new SetPasswordResponse(true, "Password set successfully. You can now login.");

                default:
                    return new SetPasswordResponse(false, "Invalid role");
            }
        } catch (IllegalArgumentException e) {
            return new SetPasswordResponse(false, e.getMessage());
        }
    }
}
