package net.urumbu.phys_lab_ms.controller;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.AttendanceSessionDto;
import net.urumbu.phys_lab_ms.dto.AttendanceRecordDto;
import net.urumbu.phys_lab_ms.service.AttendanceSessionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/sessions")
public class AttendanceSessionController {

    private final AttendanceSessionService sessionService;

    // 1. START A NEW SESSION (Teacher Action)
    // URL: POST http://localhost:8080/api/sessions
    // Request Body: { "batchId": 101, "sessionDate": "2025-12-03" }
    @PostMapping
    public ResponseEntity<AttendanceSessionDto> startSession(@RequestBody AttendanceSessionDto sessionDto) {
        AttendanceSessionDto newSession = sessionService.startAttendanceSession(sessionDto);
        return new ResponseEntity<>(newSession, HttpStatus.CREATED);
    }

    // URL: POST http://localhost:8080/api/sessions/bulk
    @PostMapping("/bulk")
    public ResponseEntity<List<AttendanceSessionDto>> startBulkSessions(@RequestBody List<AttendanceSessionDto> sessionDtos) {
        List<AttendanceSessionDto> newSessions = sessionService.startBulkAttendanceSessions(sessionDtos);
        return new ResponseEntity<>(newSessions, HttpStatus.CREATED);
    }

    // 2. RETRIEVE ATTENDANCE SHEET FOR MARKING (Teacher Action)
    // URL: GET http://localhost:8080/api/sessions/{sessionId}/records
    @GetMapping("/{sessionId}/records")
    public ResponseEntity<List<AttendanceRecordDto>> getRecordsForMarking(@PathVariable Long sessionId) {
        // This fetches all generated records (default status: PENDING) for the session
        List<AttendanceRecordDto> records = sessionService.getAttendanceRecordsBySessionId(sessionId);
        return ResponseEntity.ok(records);
    }

    // 3. GET SESSION DETAILS (Basic Read)
    // URL: GET http://localhost:8080/api/sessions/{sessionId}
    @GetMapping("/{sessionId}")
    public ResponseEntity<AttendanceSessionDto> getSessionDetails(@PathVariable Long sessionId) {
        AttendanceSessionDto session = sessionService.getSessionById(sessionId);
        return ResponseEntity.ok(session);
    }
}