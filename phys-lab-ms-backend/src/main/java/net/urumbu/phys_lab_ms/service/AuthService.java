package net.urumbu.phys_lab_ms.service;

import jakarta.annotation.Nullable;
import net.urumbu.phys_lab_ms.dto.LoginRequest;
import net.urumbu.phys_lab_ms.dto.LoginResponse;
import net.urumbu.phys_lab_ms.dto.SetPasswordRequest;
import net.urumbu.phys_lab_ms.dto.SetPasswordResponse;
import net.urumbu.phys_lab_ms.dto.StudentDto;
import net.urumbu.phys_lab_ms.dto.TeacherDto;
import net.urumbu.phys_lab_ms.dto.StaffDto;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    SetPasswordResponse setPasswordFirstTime(SetPasswordRequest request);
    void registerStudent(StudentDto studentDto);
    void registerTeacher(TeacherDto teacherDto);
    void registerStaff(StaffDto staffDto);
}
