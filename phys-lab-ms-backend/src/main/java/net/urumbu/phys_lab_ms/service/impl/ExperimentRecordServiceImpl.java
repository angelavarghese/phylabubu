package net.urumbu.phys_lab_ms.service.impl;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.ExperimentRecordDto;
import net.urumbu.phys_lab_ms.entity.AttendanceSession;
import net.urumbu.phys_lab_ms.entity.ExperimentList;
import net.urumbu.phys_lab_ms.entity.ExperimentRecord;
import net.urumbu.phys_lab_ms.entity.ExperimentRecordId;
import net.urumbu.phys_lab_ms.entity.Student;
import net.urumbu.phys_lab_ms.entity.Batch;
import net.urumbu.phys_lab_ms.exception.ResourceNotFoundException;
import net.urumbu.phys_lab_ms.mapper.ExperimentRecordMapper;
import net.urumbu.phys_lab_ms.repository.AttendanceSessionRepository;
import net.urumbu.phys_lab_ms.repository.ExperimentListRepository;
import net.urumbu.phys_lab_ms.repository.ExperimentRecordRepository;
import net.urumbu.phys_lab_ms.repository.StudentRepository;
import net.urumbu.phys_lab_ms.repository.BatchRepository;
import net.urumbu.phys_lab_ms.service.ExperimentRecordService;
import net.urumbu.phys_lab_ms.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Import for transaction management

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ExperimentRecordServiceImpl implements ExperimentRecordService {

    private final ExperimentRecordRepository recordRepository;
    private final AttendanceSessionRepository sessionRepository;
    private final StudentRepository studentRepository;
    private final ExperimentListRepository experimentListRepository;
    private final BatchRepository batchRepository;
    private final NotificationService notificationService;

    /**
     * Creates a new Experiment Record or replaces an existing one (as the PK is unique).
     */
    @Override
    @Transactional
    public ExperimentRecordDto createExperimentRecord(ExperimentRecordDto recordDto) {

        // 1. Look up all three Foreign Keys (FKs) to ensure they exist
        AttendanceSession session = sessionRepository.findById(recordDto.getSessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Attendance Session not found with ID: " + recordDto.getSessionId()));

        Student student = studentRepository.findById(recordDto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + recordDto.getStudentId()));

        ExperimentList experiment = experimentListRepository.findById(recordDto.getExpId())
                .orElseThrow(() -> new ResourceNotFoundException("Experiment not found with ID: " + recordDto.getExpId()));

        // 2. Build the Ternary Composite Key (ExperimentRecordId)
        ExperimentRecordId compositeId = new ExperimentRecordId();
        // Set the ID components using the values from the DTO
        compositeId.setSessionId(recordDto.getSessionId());
        compositeId.setStudentId(recordDto.getStudentId());
        compositeId.setExpId(recordDto.getExpId());

        // 3. Map to Entity, set the composite key and relationships
        ExperimentRecord record = ExperimentRecordMapper.mapToEntity(recordDto);
        record.setId(compositeId);

        // Set the managed entity objects for the relationships
        record.setAttendanceSession(session);
        record.setStudent(student);
        record.setExperimentList(experiment);

        // Set default status if null (e.g., PENDING)
        if (record.getStatus() == null) {
            record.setStatus("PENDING");
        }

        // 4. Save and return
        ExperimentRecord saved = recordRepository.save(record);
        return ExperimentRecordMapper.mapToDto(saved);
    }

    @Override
    @Transactional
    public List<ExperimentRecordDto> createBulkExperimentRecords(List<ExperimentRecordDto> recordsDto) {

        return recordsDto.stream()
                // Reuse the existing, robust single method for each DTO.
                // This ensures full validation and correct composite key handling for every record.
                .map(this::createExperimentRecord)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ExperimentRecordDto> getAllExperimentRecords() {
        return recordRepository.findAll().stream()
                .map(ExperimentRecordMapper::mapToDto)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all Experiment Records associated with a specific session ID.
     */
    @Override
    @Transactional(readOnly = true)
    public List<ExperimentRecordDto> getRecordsBySessionId(Long sessionId) {

        // We don't need to fetch the AttendanceSession first, we can query directly by ID component.

        // 1. Use the new repository method to find all records where the ID contains the given sessionId
        List<ExperimentRecord> records = recordRepository.findByIdSessionId(sessionId);

        if (records.isEmpty()) {
            // Optional: Throw an exception if zero records are found for this session ID
            // throw new ResourceNotFoundException("No Experiment Records found for Session ID: " + sessionId);
            // Or return an empty list gracefully:
            return List.of();
        }

        return records.stream()
                .map(ExperimentRecordMapper::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExperimentRecordDto> getRecordsByStudentId(Long studentId) {
        List<ExperimentRecord> records = recordRepository.findByIdStudentId(studentId);
        return records.stream()
                .map(ExperimentRecordMapper::mapToDto)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a single Experiment Record using its composite key.
     */
    @Override
    @Transactional(readOnly = true)
    public ExperimentRecordDto getRecordByCompositeId(Long sessionId, Long studentId, Long expId) {

        // 1. Rebuild the composite key object
        ExperimentRecordId id = new ExperimentRecordId(sessionId, studentId, expId);

        // 2. Use the repository's findById method
        ExperimentRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Experiment Record not found for Session:" + sessionId +
                                ", Student:" + studentId + ", Experiment:" + expId));

        return ExperimentRecordMapper.mapToDto(record);
    }

    /**
     * Updates the status of an existing Experiment Record.
     */
    @Override
    @Transactional
    public ExperimentRecordDto updateRecord(ExperimentRecordDto recordDto) {

        // 1. Rebuild the composite key object
        ExperimentRecordId id = new ExperimentRecordId(recordDto.getSessionId(), recordDto.getStudentId(), recordDto.getExpId());

        // 2. Find the existing record
        ExperimentRecord existingRecord = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cannot update: Experiment Record not found for IDs provided."));

        String oldStatus = existingRecord.getStatus();

        // 3. Update the status field and optional verifier information
        existingRecord.setStatus(recordDto.getStatus());
        if (recordDto.getVerifiedBy() != null) {
            existingRecord.setVerifiedBy(recordDto.getVerifiedBy());
        }
        if (recordDto.getVerifiedAt() != null) {
            String dateStr = recordDto.getVerifiedAt();
            if (!dateStr.trim().isEmpty()) {
                try {
                    // Try parsing as OffsetDateTime (handles Z and offsets like +05:30)
                    existingRecord.setVerifiedAt(java.time.OffsetDateTime.parse(dateStr).toLocalDateTime());
                } catch (java.time.format.DateTimeParseException e) {
                    // Fallback to LocalDateTime (no offset)
                    try {
                        existingRecord.setVerifiedAt(java.time.LocalDateTime.parse(dateStr));
                    } catch (java.time.format.DateTimeParseException ex) {
                        // Ignore invalid date format to prevent 500 error
                    }
                }
            }
        }

        // Trigger Notification if status changed to COMPLETED
        if ("COMPLETED".equals(recordDto.getStatus()) && !"COMPLETED".equals(oldStatus)) {
            try {
                AttendanceSession session = existingRecord.getAttendanceSession();
                if (session != null && session.getBatch() != null) {
                    Batch batch = session.getBatch();

                    // FIX: Access teacherId through the Teacher entity relationship
                    if (batch.getTeacher() != null && batch.getTeacher().getTeacherId() != null) {
                        String msg = "Student " + existingRecord.getStudent().getStudentName() +
                                " completed " + existingRecord.getExperimentList().getExpName();

                        // Pass the actual ID from the teacher object
                        notificationService.createNotification(
                                batch.getTeacher().getTeacherId(),
                                msg,
                                "EXPERIMENT_COMPLETED"
                        );
                    }
                }
            } catch (Exception e) {
                // Log error but don't fail the update
                System.err.println("Failed to send notification: " + e.getMessage());
            }
        }

        // 4. Save and return
        ExperimentRecord updated = recordRepository.save(existingRecord);
        return ExperimentRecordMapper.mapToDto(updated);
    }
}