package net.urumbu.phys_lab_ms.service.impl;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.AttendanceSessionDto;
import net.urumbu.phys_lab_ms.dto.AttendanceRecordDto;
import net.urumbu.phys_lab_ms.entity.AttendanceRecord;
import net.urumbu.phys_lab_ms.entity.AttendanceRecordId;
import net.urumbu.phys_lab_ms.entity.AttendanceSession;
import net.urumbu.phys_lab_ms.entity.Batch;
import net.urumbu.phys_lab_ms.entity.Teacher;
import net.urumbu.phys_lab_ms.entity.Student;
import net.urumbu.phys_lab_ms.exception.ResourceNotFoundException;
import net.urumbu.phys_lab_ms.mapper.AttendanceSessionMapper;
import net.urumbu.phys_lab_ms.mapper.AttendanceRecordMapper;
import net.urumbu.phys_lab_ms.repository.AttendanceSessionRepository;
import net.urumbu.phys_lab_ms.repository.AttendanceRecordRepository;
import net.urumbu.phys_lab_ms.repository.BatchRepository;
import net.urumbu.phys_lab_ms.repository.StudentRepository;
import net.urumbu.phys_lab_ms.service.AttendanceSessionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager; // <-- NEW IMPORT
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class AttendanceSessionServiceImpl implements AttendanceSessionService {

    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRecordRepository recordRepository;
    private final BatchRepository batchRepository;
    private final StudentRepository studentRepository;

    private final EntityManager entityManager; // <-- NEW INJECTION

    @Override
    @Transactional
    public AttendanceSessionDto startAttendanceSession(AttendanceSessionDto sessionDto) {

        // 1. Foreign Key Lookup: Find the Batch entity
        Batch batch = batchRepository.findById(sessionDto.getBatchId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Batch ID not found: " + sessionDto.getBatchId()));

        // 2. Derive Teacher from the Batch entity (Sanity Check)
        Teacher teacher = batch.getTeacher();

        if (teacher == null) {
            throw new ResourceNotFoundException("Batch ID " + sessionDto.getBatchId() + " is not assigned to any teacher.");
        }

        // 3. Create and Save the AttendanceSession (Parent Entity)
        AttendanceSession session = AttendanceSessionMapper.mapToEntity(sessionDto);
        session.setBatch(batch);
        // Teacher is inferred, not set directly on this entity
        AttendanceSession savedSession = sessionRepository.save(session);

        // CRITICAL FIX: Force Hibernate to execute the INSERT and populate the generated Session ID NOW.
        entityManager.flush();

        // 4. Fetch all Students for this Batch
        List<Student> students = studentRepository.findByBatch(batch);

        // 5. Generate and Individually Save Attendance Records
        List<AttendanceRecord> savedRecords = students.stream()
                .map(student -> {
                    AttendanceRecord record = new AttendanceRecord();

                    // 1. Set the relationship objects (required by @MapsId)
                    record.setAttendanceSession(savedSession);
                    record.setStudent(student);

                    // 2. Explicitly build the composite key using the generated ID
                    AttendanceRecordId recordId = new AttendanceRecordId();
                    recordId.setSessionId(savedSession.getSessionId());
                    recordId.setStudentId(student.getStudentId());
                    record.setId(recordId); // Set the composite key

                    record.setStatus("PENDING");

                    // 3. Individual save call
                    return recordRepository.save(record);
                })
                .toList();

        // 6. Return the saved Session DTO
        return AttendanceSessionMapper.mapToDto(savedSession);
    }

    @Override
    @Transactional
    public List<AttendanceSessionDto> startBulkAttendanceSessions(List<AttendanceSessionDto> sessionDtos) {

        return sessionDtos.stream()
                // Call the existing, robust single method for each DTO
                // This ensures all complex FK/composite key logic is executed correctly per session.
                .map(this::startAttendanceSession)
                .collect(java.util.stream.Collectors.toList());
    }

    // --- READ BY ID ---
    @Override
    public AttendanceSessionDto getSessionById(Long sessionId) {
        AttendanceSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance Session ID not found: " + sessionId));
        return AttendanceSessionMapper.mapToDto(session);
    }

    // --- READ RECORDS ---
    @Override
    public List<AttendanceRecordDto> getAttendanceRecordsBySessionId(Long sessionId) {
        AttendanceSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance Session ID not found: " + sessionId));

        List<AttendanceRecord> records = recordRepository.findByAttendanceSession(session);

        return records.stream()
                .map(AttendanceRecordMapper::mapToDto)
                .collect(Collectors.toList());
    }
}