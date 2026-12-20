package net.urumbu.phys_lab_ms.config;

import net.urumbu.phys_lab_ms.entity.AttendanceRecord;
import net.urumbu.phys_lab_ms.entity.AttendanceRecordId;
import net.urumbu.phys_lab_ms.entity.AttendanceSession;
import net.urumbu.phys_lab_ms.entity.Batch;
import net.urumbu.phys_lab_ms.entity.Complaint;
import net.urumbu.phys_lab_ms.entity.ExperimentList;
import net.urumbu.phys_lab_ms.entity.ExperimentRecord;
import net.urumbu.phys_lab_ms.entity.ExperimentRecordId;
import net.urumbu.phys_lab_ms.entity.Staff;
import net.urumbu.phys_lab_ms.entity.Student;
import net.urumbu.phys_lab_ms.entity.Teacher;
import net.urumbu.phys_lab_ms.repository.AttendanceRecordRepository;
import net.urumbu.phys_lab_ms.repository.AttendanceSessionRepository;
import net.urumbu.phys_lab_ms.repository.BatchRepository;
import net.urumbu.phys_lab_ms.repository.ComplaintRepository;
import net.urumbu.phys_lab_ms.repository.ExperimentListRepository;
import net.urumbu.phys_lab_ms.repository.ExperimentRecordRepository;
import net.urumbu.phys_lab_ms.repository.StaffRepository;
import net.urumbu.phys_lab_ms.repository.StudentRepository;
import net.urumbu.phys_lab_ms.repository.TeacherRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
@Profile("dev")
public class DevDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String PASSWORD_CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private final TeacherRepository teacherRepository;
    private final StaffRepository staffRepository;
    private final BatchRepository batchRepository;
    private final StudentRepository studentRepository;
    private final ExperimentListRepository experimentListRepository;
    private final AttendanceSessionRepository attendanceSessionRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final ExperimentRecordRepository experimentRecordRepository;
    private final ComplaintRepository complaintRepository;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    public DevDataSeeder(
            TeacherRepository teacherRepository,
            StaffRepository staffRepository,
            BatchRepository batchRepository,
            StudentRepository studentRepository,
            ExperimentListRepository experimentListRepository,
            AttendanceSessionRepository attendanceSessionRepository,
            AttendanceRecordRepository attendanceRecordRepository,
            ExperimentRecordRepository experimentRecordRepository,
            ComplaintRepository complaintRepository,
            PasswordEncoder passwordEncoder,
            ObjectMapper objectMapper) {
        this.teacherRepository = teacherRepository;
        this.staffRepository = staffRepository;
        this.batchRepository = batchRepository;
        this.studentRepository = studentRepository;
        this.experimentListRepository = experimentListRepository;
        this.attendanceSessionRepository = attendanceSessionRepository;
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.experimentRecordRepository = experimentRecordRepository;
        this.complaintRepository = complaintRepository;
        this.passwordEncoder = passwordEncoder;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(String... args) throws IOException {
        if (hasExistingData()) {
            log.info("Database not empty, skipping seed");
            return;
        }

        JsonNode seed = readSeed();
        List<String[]> credentials = new ArrayList<>();

        Map<String, Teacher> teachers = new HashMap<>();
        for (JsonNode row : rows(seed, "teacher")) {
            String ref = text(row, "ref");
            Teacher teacher = Teacher.builder()
                    .dept(text(row, "dept"))
                    .teacherEmail(text(row, "teacher_email"))
                    .teacherName(text(row, "teacher_name"))
                    .password(encodedPassword(ref, text(row, "teacher_email"), "TEACHER", credentials))
                    .build();
            teachers.put(ref, teacherRepository.save(teacher));
        }

        Map<String, Staff> staffMembers = new HashMap<>();
        for (JsonNode row : rows(seed, "staff")) {
            String ref = text(row, "ref");
            Staff staff = Staff.builder()
                    .staffEmail(text(row, "staff_email"))
                    .staffName(text(row, "staff_name"))
                    .password(encodedPassword(ref, text(row, "staff_email"), "STAFF", credentials))
                    .build();
            staffMembers.put(ref, staffRepository.save(staff));
        }

        Map<String, Batch> batches = new HashMap<>();
        for (JsonNode row : rows(seed, "batch")) {
            String ref = text(row, "ref");
            Batch batch = new Batch();
            batch.setBatchNo(text(row, "batch_no"));
            batch.setBranch(text(row, "branch"));
            batch.setSem(integer(row, "sem"));
            batch.setTeacher(resolve(teachers, text(row, "teacherRef"), "teacher"));
            batches.put(ref, batchRepository.save(batch));
        }

        Map<String, Student> students = new HashMap<>();
        for (JsonNode row : rows(seed, "student")) {
            String ref = text(row, "ref");
            Student student = Student.builder()
                    .studentEmail(text(row, "student_email"))
                    .studentName(text(row, "student_name"))
                    .usn(text(row, "student_usn"))
                    .password(encodedPassword(ref, text(row, "student_email"), "STUDENT", credentials))
                    .batch(resolve(batches, text(row, "batchRef"), "batch"))
                    .build();
            students.put(ref, studentRepository.save(student));
        }

        Map<String, ExperimentList> experiments = new HashMap<>();
        for (JsonNode row : rows(seed, "experiment_list")) {
            String ref = text(row, "ref");
            ExperimentList experiment = ExperimentList.builder()
                    .apparatusList(text(row, "apparatus_list"))
                    .description(text(row, "exp_description"))
                    .expName(text(row, "exp_name"))
                    .videoLink(text(row, "video_link"))
                    .build();
            experiments.put(ref, experimentListRepository.save(experiment));
        }

        Map<String, AttendanceSession> sessions = new HashMap<>();
        for (JsonNode row : rows(seed, "attendance_session")) {
            String ref = text(row, "ref");
            AttendanceSession session = AttendanceSession.builder()
                    .batch(resolve(batches, text(row, "batchRef"), "batch"))
                    .sessionDate(LocalDate.parse(text(row, "session_date")))
                    .build();
            sessions.put(ref, attendanceSessionRepository.save(session));
        }

        for (JsonNode row : rows(seed, "attendance_record")) {
            AttendanceSession session = resolve(sessions, text(row, "sessionRef"), "attendance_session");
            Student student = resolve(students, text(row, "studentRef"), "student");
            AttendanceRecord record = AttendanceRecord.builder()
                    .id(new AttendanceRecordId(session.getSessionId(), student.getStudentId()))
                    .attendanceSession(session)
                    .student(student)
                    .status(text(row, "status").toUpperCase(Locale.ROOT))
                    .build();
            attendanceRecordRepository.save(record);
        }

        for (JsonNode row : rows(seed, "experiment_record")) {
            AttendanceSession session = resolve(sessions, text(row, "sessionRef"), "attendance_session");
            Student student = resolve(students, text(row, "studentRef"), "student");
            ExperimentList experiment = resolve(experiments, text(row, "expRef"), "experiment_list");
            ExperimentRecord record = ExperimentRecord.builder()
                    .id(new ExperimentRecordId(
                            session.getSessionId(), student.getStudentId(), experiment.getExpId()))
                    .attendanceSession(session)
                    .student(student)
                    .experimentList(experiment)
                    .status(text(row, "status").toUpperCase(Locale.ROOT))
                    .build();
            experimentRecordRepository.save(record);
        }

        for (JsonNode row : rows(seed, "complaint")) {
            Complaint complaint = Complaint.builder()
                    .student(resolve(students, text(row, "studentRef"), "student"))
                    .apparatusName(text(row, "apparatus_name"))
                    .complaintDate(LocalDateTime.parse(text(row, "complaint_date")))
                    .description(text(row, "description"))
                    .status(text(row, "status"))
                    .resolvedBy(resolve(staffMembers, text(row, "resolvedByRef"), "staff"))
                    .build();
            complaintRepository.save(complaint);
        }

        log.info("Dev seed credentials (id | email | role | password):\n{}",
                formatCredentials(credentials));
        log.info("Development seed data loaded.");
    }

    private boolean hasExistingData() {
        return teacherRepository.count() > 0
                || staffRepository.count() > 0
                || batchRepository.count() > 0
                || studentRepository.count() > 0
                || experimentListRepository.count() > 0
                || attendanceSessionRepository.count() > 0
                || attendanceRecordRepository.count() > 0
                || experimentRecordRepository.count() > 0
                || complaintRepository.count() > 0;
    }

    private JsonNode readSeed() throws IOException {
        String file = System.getenv("SEED_FILE");
        if (file != null && !file.isBlank()) {
            try (InputStream input = Files.newInputStream(Path.of(file))) {
                return objectMapper.readTree(input);
            } catch (IOException | RuntimeException exception) {
                throw new IllegalStateException("Unable to load seed data from SEED_FILE: " + file, exception);
            }
        }
        try (InputStream input = new ClassPathResource("seed/demo-seed.json").getInputStream()) {
            return objectMapper.readTree(input);
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException("Unable to load classpath seed/demo-seed.json", exception);
        }
    }

    private static List<JsonNode> rows(JsonNode root, String table) {
        JsonNode tableRows = root == null ? null : root.get(table);
        if (tableRows == null || !tableRows.isArray()) {
            throw new IllegalStateException("Seed table '" + table + "' must be a JSON array");
        }
        List<JsonNode> result = new ArrayList<>();
        tableRows.forEach(result::add);
        return result;
    }

    private static String text(JsonNode row, String field) {
        JsonNode value = row == null ? null : row.get(field);
        if (value == null || value.isNull() || value.asString() == null) {
            throw new IllegalStateException("Missing required seed value '" + field + "'");
        }
        return value.asString();
    }

    private static Integer integer(JsonNode row, String field) {
        JsonNode value = row == null ? null : row.get(field);
        if (value == null || !value.isInt()) {
            throw new IllegalStateException("Missing or invalid integer seed value '" + field + "'");
        }
        return value.asInt();
    }

    private static <T> T resolve(Map<String, T> entities, String ref, String table) {
        T entity = entities.get(ref);
        if (entity == null) {
            throw new IllegalStateException(
                    "Unable to resolve seed reference '" + ref + "' in table '" + table + "'");
        }
        return entity;
    }

    private String encodedPassword(
            String ref, String email, String role, List<String[]> credentials) {
        if ("T003".equals(ref) || "S009".equals(ref)) {
            credentials.add(new String[]{ref, email, role, "NULL"});
            return null;
        }
        String password = randomPassword();
        credentials.add(new String[]{ref, email, role, password});
        return passwordEncoder.encode(password);
    }

    private static String randomPassword() {
        StringBuilder password = new StringBuilder(16);
        for (int i = 0; i < 16; i++) {
            password.append(PASSWORD_CHARACTERS.charAt(RANDOM.nextInt(PASSWORD_CHARACTERS.length())));
        }
        return password.toString();
    }

    private static String formatCredentials(List<String[]> credentials) {
        StringBuilder output = new StringBuilder();
        output.append(String.format("%-8s | %-32s | %-8s | %s%n", "id", "email", "role", "password"));
        for (String[] credential : credentials) {
            output.append(String.format("%-8s | %-32s | %-8s | %s%n",
                    credential[0], credential[1], credential[2], credential[3]));
        }
        return output.toString();
    }
}
