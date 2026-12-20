package net.urumbu.phys_lab_ms.controller;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.AttendanceSessionDto;
import net.urumbu.phys_lab_ms.dto.AttendanceRecordDto;
import net.urumbu.phys_lab_ms.service.AuthzService;
import net.urumbu.phys_lab_ms.service.AttendanceSessionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/sessions")
public class AttendanceSessionController {

    private final AttendanceSessionService sessionService;
    private final AuthzService authz;

    // 1. START A NEW SESSION (Teacher Action)
    // URL: POST http://localhost:8080/api/sessions
    // Request Body: { "batchId": 101, "sessionDate": "2025-12-03" }
    @PostMapping
    @PreAuthorize("(@authz.isStaff(authentication) or @authz.isTeacher(authentication)) and @authz.canAccessBatch(#sessionDto.batchId, authentication)")
    public ResponseEntity<AttendanceSessionDto> startSession(@RequestBody AttendanceSessionDto sessionDto) {
        AttendanceSessionDto newSession = sessionService.startAttendanceSession(sessionDto);
        return new ResponseEntity<>(newSession, HttpStatus.CREATED);
    }

    // URL: POST http://localhost:8080/api/sessions/bulk
    @PostMapping("/bulk")
    @PreAuthorize("@authz.canManageAttendanceSessions(#sessionDtos, authentication)")
    public ResponseEntity<List<AttendanceSessionDto>> startBulkSessions(@RequestBody List<AttendanceSessionDto> sessionDtos) {
        List<AttendanceSessionDto> newSessions = sessionService.startBulkAttendanceSessions(sessionDtos);
        return new ResponseEntity<>(newSessions, HttpStatus.CREATED);
    }

    // 2. RETRIEVE ATTENDANCE SHEET FOR MARKING (Teacher Action)
    // URL: GET http://localhost:8080/api/sessions/{sessionId}/records
    @GetMapping("/{sessionId}/records")
    @PreAuthorize("@authz.isStaff(authentication) or (@authz.isTeacher(authentication) and @authz.canAccessSession(#sessionId, authentication))")
    public ResponseEntity<List<AttendanceRecordDto>> getRecordsForMarking(@PathVariable Long sessionId) {
        // This fetches all generated records (default status: PENDING) for the session
        List<AttendanceRecordDto> records = sessionService.getAttendanceRecordsBySessionId(sessionId);
        return ResponseEntity.ok(records);
    }

    // 3. GET SESSION DETAILS (Basic Read)
    // URL: GET http://localhost:8080/api/sessions/{sessionId}
    @GetMapping("/{sessionId}")
    @PreAuthorize("@authz.canAccessSession(#sessionId, authentication)")
    public ResponseEntity<AttendanceSessionDto> getSessionDetails(@PathVariable Long sessionId) {
        AttendanceSessionDto session = sessionService.getSessionById(sessionId);
        return ResponseEntity.ok(session);
    }

    // 4. LIST SESSIONS (optional filters: teacherId, batchId)
    // URL: GET http://localhost:8080/api/sessions?teacherId=1
    @GetMapping
    @PreAuthorize("@authz.canListSessions(#teacherId, #batchId, authentication)")
    public ResponseEntity<List<AttendanceSessionDto>> listSessions(
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) Long batchId,
            Authentication authentication) {

        Long scopedTeacherId = teacherId;
        Long scopedBatchId = batchId;
        if (authz.isTeacher(authentication)) {
            scopedTeacherId = authz.currentUserId(authentication);
        } else if (authz.isStudent(authentication)) {
            scopedBatchId = authz.currentStudentBatchId(authentication);
        }
        List<AttendanceSessionDto> sessions = sessionService.getSessions(scopedTeacherId, scopedBatchId);
        return ResponseEntity.ok(sessions);
    }

    // DELETE a session (teacher action) - removes its attendance records as well
    @DeleteMapping("/{sessionId}")
    @PreAuthorize("@authz.canAccessSession(#sessionId, authentication) and (@authz.isStaff(authentication) or @authz.isTeacher(authentication))")
    public ResponseEntity<Void> deleteSession(@PathVariable Long sessionId) {
        sessionService.deleteSession(sessionId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{sessionId}/notify")
    @PreAuthorize("@authz.canAccessSession(#sessionId, authentication) and (@authz.isStaff(authentication) or @authz.isTeacher(authentication))")
    public ResponseEntity<Void> sendSessionReminders(@PathVariable Long sessionId) {
        sessionService.sendSessionReminders(sessionId);
        return ResponseEntity.ok().build();
    }

}