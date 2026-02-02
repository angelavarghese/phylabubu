package net.urumbu.phys_lab_ms.service.impl;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.AttendanceSessionDto;
import net.urumbu.phys_lab_ms.dto.AttendanceRecordDto;
import net.urumbu.phys_lab_ms.entity.*;
import net.urumbu.phys_lab_ms.exception.ResourceNotFoundException;
import net.urumbu.phys_lab_ms.mapper.AttendanceSessionMapper;
import net.urumbu.phys_lab_ms.mapper.AttendanceRecordMapper;
import net.urumbu.phys_lab_ms.repository.*;
import net.urumbu.phys_lab_ms.service.AttendanceSessionService;
import net.urumbu.phys_lab_ms.service.EmailService;
import net.urumbu.phys_lab_ms.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class AttendanceSessionServiceImpl implements AttendanceSessionService {

    private final AttendanceSessionRepository sessionRepository;
    private final BatchRepository batchRepository;
    private final StudentRepository studentRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final ExperimentListRepository experimentListRepository;
    private final ExperimentRecordRepository experimentRecordRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;

    @Override
    @Transactional
    public AttendanceSessionDto startAttendanceSession(AttendanceSessionDto sessionDto) {
        // 1. Find the Batch
        Batch batch = batchRepository.findById(sessionDto.getBatchId())
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found: " + sessionDto.getBatchId()));

        // 2. Save the Session
        AttendanceSession session = AttendanceSessionMapper.mapToEntity(sessionDto);
        session.setBatch(batch);

        // Goal 1: Log Start Time and End Time (Start + 2 hours)
        session.setStartTime(LocalTime.now());
        session.setEndTime(LocalTime.now().plusHours(2));

        AttendanceSession savedSession = sessionRepository.save(session);

        // 3. AUTO-GENERATE: Use findAll() and filter in memory to avoid custom repo methods
        List<AttendanceRecord> initialRecords = studentRepository.findAll().stream()
                .filter(student -> student.getBatch() != null &&
                        student.getBatch().getBatchId().equals(batch.getBatchId()))
                .map(student -> {
                    AttendanceRecord record = new AttendanceRecord();
                    AttendanceRecordId id = new AttendanceRecordId(savedSession.getSessionId(), student.getStudentId());
                    record.setId(id);
                    record.setAttendanceSession(savedSession);
                    record.setStudent(student);
                    record.setStatus("PRESENT");
                    return record;
                })
                .collect(Collectors.toList());

        attendanceRecordRepository.saveAll(initialRecords);

        // 4. AUTO-ASSIGN EXPERIMENTS (Round Robin Logic)
        // Logic: ExpSet = ((StudentSet - 1) + (SessionNum - 1)) % TotalSets + 1

        List<ExperimentList> allExperiments = experimentListRepository.findAll();
        // Get distinct, sorted experiment sets to handle non-contiguous set IDs
        List<Integer> distinctExpSets = allExperiments.stream()
                .map(ExperimentList::getExpSet)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        
        int totalSets = distinctExpSets.size();

        // Determine Session Number (1-based index) by counting existing sessions for this batch
        long sessionNumber = sessionRepository.findAll().stream()
                .filter(s -> s.getBatch() != null && s.getBatch().getBatchId().equals(batch.getBatchId()))
                .count(); // This includes the current session we just saved

        // Get distinct sorted student sets from the students in this session to determine rotation index
        List<Integer> distinctStudentSets = initialRecords.stream()
                .map(r -> r.getStudent().getStudentSet() != null ? r.getStudent().getStudentSet() : 1)
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        List<ExperimentRecord> experimentRecords = initialRecords.stream().flatMap(attRecord -> {
            Student s = attRecord.getStudent();
            if (totalSets == 0) return java.util.stream.Stream.empty();

            int studentSet = s.getStudentSet() != null ? s.getStudentSet() : 1;

            // Find the rank of this student set among all sets in the batch
            int groupIndex = distinctStudentSets.indexOf(studentSet);
            if (groupIndex == -1) groupIndex = 0;

            // Calculate 0-based index for rotation: (GroupIndex + SessionIndex) % TotalSets
            int setIndex = (groupIndex + (int)(sessionNumber - 1)) % totalSets;
            // Handle potential negative result
            if (setIndex < 0) setIndex += totalSets;
            
            int targetExpSet = distinctExpSets.get(setIndex);

            List<ExperimentList> assignedExps = allExperiments.stream()
                    .filter(e -> e.getExpSet() != null && e.getExpSet() == targetExpSet)
                    .collect(Collectors.toList());

            return assignedExps.stream().map(exp -> new ExperimentRecord(
                    new ExperimentRecordId(savedSession.getSessionId(), s.getStudentId(), exp.getExpId()),
                    savedSession, s, exp, "PENDING", null, null, null));
        }).collect(Collectors.toList());

        experimentRecordRepository.saveAll(experimentRecords);

        // 5. Notify Students
        Map<Long, List<ExperimentRecord>> recordsByStudent = experimentRecords.stream()
                .collect(Collectors.groupingBy(r -> r.getStudent().getStudentId()));

                recordsByStudent.forEach((studentId, records) -> {
                        // Student-facing message lists experiments and batch/date
                        String expNames = records.stream()
                                        .map(r -> r.getExperimentList().getExpName())
                                        .collect(Collectors.joining(", "));
                        String message = "Experiments assigned: " + expNames + " | Batch " + batch.getBatchNo() + " | Session " + savedSession.getSessionDate();
                        notificationService.createNotification(studentId, message, "EXPERIMENT_ASSIGNED");
                });

        return AttendanceSessionMapper.mapToDto(savedSession);
    }

    @Override
    public List<AttendanceRecordDto> getAttendanceRecordsBySessionId(Long sessionId) {
        // Use findAll() and filter by the session ID component of the Composite ID
        return attendanceRecordRepository.findAll().stream()
                .filter(record -> record.getId().getSessionId().equals(sessionId))
                .map(AttendanceRecordMapper::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<AttendanceSessionDto> getSessions(Long teacherId, Long batchId) {
        return sessionRepository.findAll().stream()
                .filter(s -> (batchId == null || s.getBatch().getBatchId().equals(batchId)))
                .filter(s -> (teacherId == null ||
                        (s.getBatch().getTeacher() != null &&
                                s.getBatch().getTeacher().getTeacherId().equals(teacherId))))
                .map(AttendanceSessionMapper::mapToDto)
                .collect(Collectors.toList());
    }

    // --- Standard implementations for the rest ---

    @Override
    @Transactional
    public List<AttendanceSessionDto> startBulkAttendanceSessions(List<AttendanceSessionDto> sessionDtos) {
        return sessionDtos.stream().map(this::startAttendanceSession).collect(Collectors.toList());
    }

    @Override
    public AttendanceSessionDto getSessionById(Long sessionId) {
        AttendanceSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found with id: " + sessionId));
        return AttendanceSessionMapper.mapToDto(session);
    }

    @Override
    @Transactional
    public void deleteSession(Long sessionId) {
        AttendanceSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found with id: " + sessionId));
        sessionRepository.delete(session);
    }

    @Override
    public void sendSessionReminders(Long sessionId) {
        AttendanceSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found with id: " + sessionId));

        List<ExperimentRecord> records = experimentRecordRepository.findByIdSessionId(sessionId);

        Map<Long, List<ExperimentRecord>> recordsByStudent = records.stream()
                .collect(Collectors.groupingBy(r -> r.getStudent().getStudentId()));

        recordsByStudent.forEach((studentId, studentRecords) -> {
            if (studentRecords.isEmpty()) return;
            Student student = studentRecords.get(0).getStudent();

            String expNames = studentRecords.stream()
                    .map(r -> r.getExperimentList().getExpName())
                    .collect(Collectors.joining(", "));

            if (student.getStudentEmail() != null && !student.getStudentEmail().isEmpty()) {
                String subject = "Reminder: Lab Session Assignment for " + session.getSessionDate();
                String body = "Dear " + student.getStudentName() + ",\n\n" +
                        "This is a reminder to prepare for the following experiments assigned for the upcoming session on " + session.getSessionDate() + ":\n" +
                        expNames + "\n\nPlease ensure you have reviewed the materials.";
                emailService.sendSimpleMessage(student.getStudentEmail(), subject, body);
            }
        });
    }

    @Override
    public void sendNextSessionReminders(Long batchId) {
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found: " + batchId));

        // 1. Calculate Next Session Number
        long currentSessionCount = sessionRepository.findAll().stream()
                .filter(s -> s.getBatch() != null && s.getBatch().getBatchId().equals(batchId))
                .count();
        long nextSessionNum = currentSessionCount + 1;

        // 2. Get Students and Experiments
        List<Student> students = studentRepository.findByBatch(batch);
        List<ExperimentList> allExperiments = experimentListRepository.findAll();
        
        List<Integer> distinctExpSets = allExperiments.stream()
                .map(ExperimentList::getExpSet)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        int totalSets = distinctExpSets.size();

        if (totalSets == 0 || students.isEmpty()) return;

        // 3. Calculate Assignments and Send Emails
        List<Integer> distinctStudentSets = students.stream()
                .map(s -> s.getStudentSet() != null ? s.getStudentSet() : 1)
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        for (Student student : students) {
            int studentSet = student.getStudentSet() != null ? student.getStudentSet() : 1;
            int groupIndex = distinctStudentSets.indexOf(studentSet);
            if (groupIndex == -1) groupIndex = 0;

            int setIndex = (groupIndex + (int)(nextSessionNum - 1)) % totalSets;
            if (setIndex < 0) setIndex += totalSets;
            
            int targetExpSet = distinctExpSets.get(setIndex);
            String expNames = allExperiments.stream()
                    .filter(e -> e.getExpSet() != null && e.getExpSet() == targetExpSet)
                    .map(ExperimentList::getExpName)
                    .collect(Collectors.joining(", "));

            String subject = "Preparation for Next Lab Session (Session " + nextSessionNum + ")";
            String body = "Dear " + student.getStudentName() + ",\n\n" +
                    "For the upcoming lab session, you will be performing the following experiments:\n" +
                    expNames + "\n\nPlease come prepared.";
            
            if (student.getStudentEmail() != null && !student.getStudentEmail().isEmpty()) {
                emailService.sendSimpleMessage(student.getStudentEmail(), subject, body);
            }
        }
    }
}