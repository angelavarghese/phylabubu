package net.urumbu.phys_lab_ms.service;

import net.urumbu.phys_lab_ms.dto.AttendanceRecordDto;
import net.urumbu.phys_lab_ms.dto.AttendanceSessionDto;

import java.util.List;

public interface AttendanceSessionService {
    AttendanceSessionDto startAttendanceSession(AttendanceSessionDto sessionDto);
    List<AttendanceRecordDto> getAttendanceRecordsBySessionId(Long sessionId);
    List<AttendanceSessionDto> getSessions(Long teacherId, Long batchId);
    List<AttendanceSessionDto> startBulkAttendanceSessions(List<AttendanceSessionDto> sessionDtos);
    AttendanceSessionDto getSessionById(Long sessionId);
    void deleteSession(Long sessionId);
    void sendSessionReminders(Long sessionId);
    void sendNextSessionReminders(Long batchId);
}