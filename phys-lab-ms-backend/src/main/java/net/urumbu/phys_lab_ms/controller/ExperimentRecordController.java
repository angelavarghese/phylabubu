package net.urumbu.phys_lab_ms.controller;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.ExperimentRecordDto;
import net.urumbu.phys_lab_ms.service.ExperimentRecordService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/experiment-records")
public class ExperimentRecordController {

    private final ExperimentRecordService recordService;

    // 1. CREATE RECORD (Marking Completion)
    // URL: POST http://localhost:8080/api/experiment-records
    // NOTE: This creates or updates a single record based on the three key IDs.
    @PostMapping
    public ResponseEntity<ExperimentRecordDto> createRecord(@RequestBody ExperimentRecordDto recordDto) {
        ExperimentRecordDto saved = recordService.createExperimentRecord(recordDto);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<ExperimentRecordDto>> createBulkRecords(@RequestBody List<ExperimentRecordDto> recordsDto) {
        List<ExperimentRecordDto> savedRecords = recordService.createBulkExperimentRecords(recordsDto);
        return new ResponseEntity<>(savedRecords, HttpStatus.CREATED);
    }

    // 2. UPDATE RECORD STATUS
    // URL: PUT http://localhost:8080/api/experiment-records
    @PutMapping
    public ResponseEntity<ExperimentRecordDto> updateRecord(@RequestBody ExperimentRecordDto recordDto) {
        ExperimentRecordDto updated = recordService.updateRecord(recordDto);
        return ResponseEntity.ok(updated);
    }

    // 3. GET SINGLE RECORD (using composite key components in query params)
    // URL: GET http://localhost:8080/api/experiment-records?session=1&student=10&exp=5
    @GetMapping
    public ResponseEntity<ExperimentRecordDto> getRecord(
            @RequestParam Long sessionId,
            @RequestParam Long studentId,
            @RequestParam Long expId) {

        ExperimentRecordDto record = recordService.getRecordByCompositeId(sessionId, studentId, expId);
        return ResponseEntity.ok(record);
    }
}