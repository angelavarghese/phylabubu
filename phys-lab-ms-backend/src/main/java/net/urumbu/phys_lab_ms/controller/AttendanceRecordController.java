package net.urumbu.phys_lab_ms.controller;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.AttendanceRecordDto;
import net.urumbu.phys_lab_ms.service.AuthzService;
import net.urumbu.phys_lab_ms.service.AttendanceRecordService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/attendance-records")
public class AttendanceRecordController {

    private final AttendanceRecordService attendanceRecordService;
    private final AuthzService authz;

    // URL: PUT http://localhost:8080/api/attendance-records
    // Request Body: [{ "sessionId": X, "studentId": Y, "status": "PRESENT" }, ...]
    @PutMapping
    @PreAuthorize("@authz.canManageAttendanceRecords(#recordDtos, authentication)")
    public ResponseEntity<List<AttendanceRecordDto>> updateAttendanceRecords(@RequestBody List<AttendanceRecordDto> recordDtos) {
        List<AttendanceRecordDto> updated = attendanceRecordService.updateAttendanceRecords(recordDtos);
        return ResponseEntity.ok(updated);
    }

    // URL: GET http://localhost:8080/api/attendance-records?studentId=1
    @GetMapping
    @PreAuthorize("@authz.canReadAttendanceQuery(#studentId, #sessionId, authentication)")
    public ResponseEntity<List<AttendanceRecordDto>> getAttendanceRecords(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long sessionId,
            Authentication authentication) {
        List<AttendanceRecordDto> records;
        if (studentId != null) {
            records = attendanceRecordService.getAttendanceRecordsByStudentId(studentId);
        } else if (sessionId != null) {
            records = attendanceRecordService.getAttendanceRecordsBySessionId(sessionId);
        } else {
            records = attendanceRecordService.getAllAttendanceRecords();
        }
        return ResponseEntity.ok(records.stream()
                .filter(record -> sessionId == null || sessionId.equals(record.getSessionId()))
                .filter(record -> authz.canAccessAttendanceRecord(record, authentication))
                .toList());
    }

    // DELETE specific attendance records by passing an array of { sessionId, studentId }
    @DeleteMapping
    @PreAuthorize("@authz.canManageAttendanceRecords(#recordDtos, authentication)")
    public ResponseEntity<Void> deleteAttendanceRecords(@RequestBody List<AttendanceRecordDto> recordDtos) {
        attendanceRecordService.deleteAttendanceRecords(recordDtos);
        return ResponseEntity.noContent().build();
    }
}
