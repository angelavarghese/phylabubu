package net.urumbu.phys_lab_ms.service;

import net.urumbu.phys_lab_ms.dto.AttendanceRecordDto;
import java.util.List;

public interface AttendanceRecordService {
    // Updates the status for one or more records received from the teacher.
    List<AttendanceRecordDto> updateAttendanceMarks(List<AttendanceRecordDto> recordsToUpdate);
    
    // Alias for updateAttendanceMarks for consistency
    List<AttendanceRecordDto> updateAttendanceRecords(List<AttendanceRecordDto> recordDtos);

    // Fetch records by student
    List<AttendanceRecordDto> getAttendanceRecordsByStudentId(Long studentId);

    // Fetch records by session
    List<AttendanceRecordDto> getAttendanceRecordsBySessionId(Long sessionId);

    // Fetch all records
    List<AttendanceRecordDto> getAllAttendanceRecords();

    // Delete specific attendance records provided as DTOs (sessionId + studentId)
    void deleteAttendanceRecords(java.util.List<AttendanceRecordDto> recordDtos);
}