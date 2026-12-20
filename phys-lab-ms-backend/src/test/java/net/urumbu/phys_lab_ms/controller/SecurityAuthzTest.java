package net.urumbu.phys_lab_ms.controller;

import net.urumbu.phys_lab_ms.entity.ActivationToken;
import net.urumbu.phys_lab_ms.entity.AttendanceSession;
import net.urumbu.phys_lab_ms.entity.Batch;
import net.urumbu.phys_lab_ms.entity.Student;
import net.urumbu.phys_lab_ms.entity.Staff;
import net.urumbu.phys_lab_ms.entity.Teacher;
import net.urumbu.phys_lab_ms.repository.ActivationTokenRepository;
import net.urumbu.phys_lab_ms.repository.AttendanceSessionRepository;
import net.urumbu.phys_lab_ms.repository.BatchRepository;
import net.urumbu.phys_lab_ms.repository.ExperimentRecordRepository;
import net.urumbu.phys_lab_ms.repository.StudentRepository;
import net.urumbu.phys_lab_ms.repository.AttendanceRecordRepository;
import net.urumbu.phys_lab_ms.repository.StaffRepository;
import net.urumbu.phys_lab_ms.repository.TeacherRepository;
import net.urumbu.phys_lab_ms.service.EmailService;
import net.urumbu.phys_lab_ms.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "jwt.secret=0123456789abcdef0123456789abcdef",
        "app.jwt.expiration-minutes=60"
})
class SecurityAuthzTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private StudentRepository studentRepository;

    @MockitoBean
    private BatchRepository batchRepository;

    @MockitoBean
    private AttendanceSessionRepository attendanceSessionRepository;

    @MockitoBean
    private AttendanceRecordRepository attendanceRecordRepository;

    @MockitoBean
    private ExperimentRecordRepository experimentRecordRepository;

    @MockitoBean
    private TeacherRepository teacherRepository;

    @MockitoBean
    private StaffRepository staffRepository;

    @MockitoBean
    private ActivationTokenRepository activationTokenRepository;

    @MockitoBean
    private EmailService emailService;

    @Test
    void unauthenticatedRequestToStudents_returns401() throws Exception {
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void studentRequestingAnotherStudentsData_returns403() throws Exception {
        String studentToken = jwtService.generateToken(10L, "student", "s10@example.com", "Student 10");

        mockMvc.perform(get("/api/students/99")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void studentFilteringAttendanceByAnotherStudent_returns403() throws Exception {
        String studentToken = jwtService.generateToken(10L, "student", "s10@example.com", "Student 10");

        mockMvc.perform(get("/api/attendance-records")
                        .param("studentId", "99")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void teacherReadingSessionOutsideOwnedBatch_returns403() throws Exception {
        Teacher owner = Teacher.builder().teacherId(50L).build();
        Batch batch = new Batch();
        batch.setBatchId(7L);
        batch.setTeacher(owner);
        AttendanceSession session = AttendanceSession.builder()
                .sessionId(99L)
                .batch(batch)
                .build();
        when(attendanceSessionRepository.findById(99L)).thenReturn(Optional.of(session));
        when(batchRepository.findById(7L)).thenReturn(Optional.of(batch));
        String teacherToken = jwtService.generateToken(10L, "teacher", "t10@example.com", "Teacher 10");

        mockMvc.perform(get("/api/sessions/99")
                        .header("Authorization", "Bearer " + teacherToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void firstLoginWithoutActivationCode_returns400AndDoesNotSavePassword() throws Exception {
        Student student = Student.builder()
                .studentId(4L)
                .studentName("First Student")
                .studentEmail("first@example.com")
                .password(null)
                .build();
        when(studentRepository.findByStudentEmail("first@example.com")).thenReturn(Optional.of(student));

        mockMvc.perform(post("/api/auth/set-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "first@example.com",
                                  "role": "student",
                                  "password": "N0tSame!Password"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("activation code")));

        verify(activationTokenRepository, never()).consumeIfValid(any(), any(), any(), any());
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void firstLoginWithValidActivationCode_setsPasswordAndConsumesHashedCode() throws Exception {
        Student student = Student.builder()
                .studentId(6L)
                .studentName("First Student")
                .studentEmail("valid@example.com")
                .password(null)
                .build();
        when(studentRepository.findByStudentEmail("valid@example.com")).thenReturn(Optional.of(student));
        when(activationTokenRepository.consumeIfValid(
                anyString(), eq("student"), eq(6L), any())).thenReturn(1);

        mockMvc.perform(post("/api/auth/set-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "valid@example.com",
                                  "role": "student",
                                  "password": "N0tSame!Password",
                                  "activationToken": "opaque-activation-code"
                                }
                                """))
                .andExpect(status().isOk());

        ArgumentCaptor<String> tokenHashCaptor = ArgumentCaptor.forClass(String.class);
        verify(activationTokenRepository).consumeIfValid(
                tokenHashCaptor.capture(), eq("student"), eq(6L), any());
        org.junit.jupiter.api.Assertions.assertNotEquals("opaque-activation-code", tokenHashCaptor.getValue());
        ArgumentCaptor<Student> studentCaptor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).save(studentCaptor.capture());
        org.junit.jupiter.api.Assertions.assertTrue(
                passwordEncoder.matches("N0tSame!Password", studentCaptor.getValue().getPassword()));
    }

    @Test
    void firstLoginSendsHashedActivationTokenWithoutReturningItInResponse() throws Exception {
        Student student = Student.builder()
                .studentId(5L)
                .studentName("First Student")
                .studentEmail("activation@example.com")
                .password(null)
                .build();
        when(studentRepository.findByStudentName("activation@example.com")).thenReturn(Optional.empty());
        when(studentRepository.findByStudentEmail("activation@example.com")).thenReturn(Optional.of(student));

        var result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "activation@example.com",
                                  "password": "ignored",
                                  "role": "student"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andReturn();

        ArgumentCaptor<ActivationToken> tokenCaptor = ArgumentCaptor.forClass(ActivationToken.class);
        verify(activationTokenRepository).save(tokenCaptor.capture());
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService).sendSimpleMessage(eq("activation@example.com"), any(), messageCaptor.capture());
        String message = messageCaptor.getValue();
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("(?m)^([A-Za-z0-9_-]{43})$")
                .matcher(message);
        org.junit.jupiter.api.Assertions.assertTrue(matcher.find());
        assertNotEquals(matcher.group(1), tokenCaptor.getValue().getTokenHash());
        org.junit.jupiter.api.Assertions.assertFalse(result.getResponse().getContentAsString().contains(matcher.group(1)));
    }

    @Test
    void staffRequestingStudents_returns200() throws Exception {
        when(studentRepository.findAll()).thenReturn(List.of(Student.builder().studentId(1L).build()));
        String staffToken = jwtService.generateToken(1L, "staff", "staff@example.com", "Staff");

        mockMvc.perform(get("/api/students")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk());
    }

    @Test
    void studentUpdateCannotChangePasswordOrPrimaryKey() throws Exception {
        Batch batch = new Batch();
        batch.setBatchId(3L);
        Student student = Student.builder()
                .studentId(1L)
                .studentName("Before")
                .studentEmail("student@example.com")
                .usn("USN1")
                .password("$2a$stored-hash")
                .batch(batch)
                .build();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(batchRepository.findById(3L)).thenReturn(Optional.of(batch));
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));
        String staffToken = jwtService.generateToken(1L, "staff", "staff@example.com", "Staff");

        mockMvc.perform(put("/api/students/1")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentId": 99,
                                  "studentName": "After",
                                  "usn": "USN1",
                                  "batchId": 3,
                                  "password": null,
                                  "role": "STAFF"
                                }
                                """))
                .andExpect(status().isOk());

        org.junit.jupiter.api.Assertions.assertEquals(1L, student.getStudentId());
        org.junit.jupiter.api.Assertions.assertEquals("$2a$stored-hash", student.getPassword());
        verify(studentRepository).save(student);
    }

    @Test
    void teacherUpdateCannotChangePasswordOrPrimaryKey() throws Exception {
        Teacher teacher = Teacher.builder()
                .teacherId(2L)
                .teacherName("Before")
                .teacherEmail("teacher@example.com")
                .dept("Physics")
                .password("$2a$teacher-hash")
                .build();
        when(teacherRepository.findById(2L)).thenReturn(Optional.of(teacher));
        when(teacherRepository.save(any(Teacher.class))).thenAnswer(invocation -> invocation.getArgument(0));
        String staffToken = jwtService.generateToken(1L, "staff", "staff@example.com", "Staff");

        mockMvc.perform(put("/api/teachers/2")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "teacherId": 88,
                                  "teacherName": "After",
                                  "teacherEmail": "teacher@example.com",
                                  "dept": "Physics",
                                  "password": null,
                                  "role": "STAFF"
                                }
                                """))
                .andExpect(status().isOk());

        org.junit.jupiter.api.Assertions.assertEquals(2L, teacher.getTeacherId());
        org.junit.jupiter.api.Assertions.assertEquals("$2a$teacher-hash", teacher.getPassword());
        verify(teacherRepository).save(teacher);
    }

    @Test
    void staffUpdateCannotChangePasswordOrPrimaryKey() throws Exception {
        Staff staff = Staff.builder()
                .staffId(3L)
                .staffName("Before")
                .staffEmail("staff@example.com")
                .password("$2a$staff-hash")
                .build();
        when(staffRepository.findById(3L)).thenReturn(Optional.of(staff));
        when(staffRepository.save(any(Staff.class))).thenAnswer(invocation -> invocation.getArgument(0));
        String staffToken = jwtService.generateToken(1L, "staff", "admin@example.com", "Admin");

        mockMvc.perform(put("/api/staff/3")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "staffId": 77,
                                  "staffName": "After",
                                  "staffEmail": "staff@example.com",
                                  "password": null,
                                  "role": "ADMIN"
                                }
                                """))
                .andExpect(status().isOk());

        org.junit.jupiter.api.Assertions.assertEquals(3L, staff.getStaffId());
        org.junit.jupiter.api.Assertions.assertEquals("$2a$staff-hash", staff.getPassword());
        verify(staffRepository).save(staff);
    }
}
