package net.urumbu.phys_lab_ms.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.urumbu.phys_lab_ms.dto.ExperimentRecordDto;
import net.urumbu.phys_lab_ms.service.ExperimentRecordService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing Experiment Records.
 * Combined logic to handle single fetches, filtered lists, and bulk operations.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/experiment-records")
public class ExperimentRecordController {

    private final ExperimentRecordService recordService;

    // --- READ OPERATIONS ---

    /**
     * GET /api/experiment-records
     * Supports filtering by sessionId OR studentId.
     * If both are missing, returns all records.
     */
    @GetMapping
    public ResponseEntity<List<ExperimentRecordDto>> getRecords(
            @RequestParam(required = false) Long sessionId,
            @RequestParam(required = false) Long studentId) {

        if (sessionId != null) {
            return ResponseEntity.ok(recordService.getRecordsBySessionId(sessionId));
        }

        if (studentId != null) {
            return ResponseEntity.ok(recordService.getRecordsByStudentId(studentId));
        }

        return ResponseEntity.ok(recordService.getAllExperimentRecords());
    }

    /**
     * GET /api/experiment-records/detail?sessionId=1&studentId=2&expId=3
     * Specifically for fetching a single record via the composite key.
     */
    @GetMapping("/detail")
    public ResponseEntity<ExperimentRecordDto> getSingleRecord(
            @RequestParam Long sessionId,
            @RequestParam Long studentId,
            @RequestParam Long expId) {

        ExperimentRecordDto record = recordService.getRecordByCompositeId(sessionId, studentId, expId);

        // Return 404 if the service returns null (record not found)
        if (record == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(record);
    }

    // --- WRITE OPERATIONS ---

    /**
     * POST /api/experiment-records
     * Create a single record.
     */
    @PostMapping
    public ResponseEntity<ExperimentRecordDto> createRecord(@Valid @RequestBody ExperimentRecordDto recordDto) {
        ExperimentRecordDto saved = recordService.createExperimentRecord(recordDto);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    /**
     * POST /api/experiment-records/bulk
     * Create multiple records at once.
     */
    @PostMapping("/bulk")
    public ResponseEntity<List<ExperimentRecordDto>> createBulk(@Valid @RequestBody List<ExperimentRecordDto> recordsDto) {
        List<ExperimentRecordDto> savedRecords = recordService.createBulkExperimentRecords(recordsDto);
        return new ResponseEntity<>(savedRecords, HttpStatus.CREATED);
    }

    /**
     * PUT /api/experiment-records
     * Updates an existing record based on the DTO content.
     */
    @PutMapping
    public ResponseEntity<ExperimentRecordDto> updateRecord(@Valid @RequestBody ExperimentRecordDto recordDto) {
        ExperimentRecordDto updated = recordService.updateRecord(recordDto);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    /**
     * PUT /api/experiment-records/verify
     * Dedicated endpoint for verifying a record.
     */
    @PutMapping("/verify")
    public ResponseEntity<ExperimentRecordDto> verifyRecord(@Valid @RequestBody ExperimentRecordDto recordDto) {
        ExperimentRecordDto updated = recordService.updateRecord(recordDto);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }
}