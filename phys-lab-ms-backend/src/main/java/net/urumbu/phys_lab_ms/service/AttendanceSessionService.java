package net.urumbu.phys_lab_ms.service;

import net.urumbu.phys_lab_ms.dto.AttendanceSessionDto;
import net.urumbu.phys_lab_ms.dto.AttendanceRecordDto;
import java.util.List;

public interface AttendanceSessionService {
    // 1. Creates the session and automatically generates all PENDING records
    AttendanceSessionDto startAttendanceSession(AttendanceSessionDto sessionDto);

    List<AttendanceSessionDto> startBulkAttendanceSessions(List<AttendanceSessionDto> sessionDtos);

    // 2. Fetches all PENDING/EXISTING records for a teacher to mark
    List<AttendanceRecordDto> getAttendanceRecordsBySessionId(Long sessionId);

    // 3. Gets session by ID
    AttendanceSessionDto getSessionById(Long sessionId);
}