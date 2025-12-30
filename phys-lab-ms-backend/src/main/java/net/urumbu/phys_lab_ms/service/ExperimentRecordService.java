package net.urumbu.phys_lab_ms.service;

import net.urumbu.phys_lab_ms.dto.ExperimentRecordDto;
import java.util.List;

public interface ExperimentRecordService {

    // 1. Creates a single record (marks one student completed/pending for one experiment)
    ExperimentRecordDto createExperimentRecord(ExperimentRecordDto recordDto);

    // NEW: Method for bulk creation/update
    List<ExperimentRecordDto> createBulkExperimentRecords(List<ExperimentRecordDto> recordsDto);

    // Retrieve all records
    List<ExperimentRecordDto> getAllExperimentRecords();

    // 2. Retrieves records for a given session or student (for reporting)
    List<ExperimentRecordDto> getRecordsBySessionId(Long sessionId);

    // Retrieves records for a given student id
    List<ExperimentRecordDto> getRecordsByStudentId(Long studentId);

    // 3. Gets a specific record by its composite ID
    ExperimentRecordDto getRecordByCompositeId(Long sessionId, Long studentId, Long expId);

    // 4. Update the status of an existing record
    ExperimentRecordDto updateRecord(ExperimentRecordDto recordDto);
}