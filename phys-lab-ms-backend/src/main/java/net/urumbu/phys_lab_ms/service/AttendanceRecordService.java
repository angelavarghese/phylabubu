package net.urumbu.phys_lab_ms.service;

import net.urumbu.phys_lab_ms.dto.AttendanceRecordDto;
import java.util.List;

public interface AttendanceRecordService {
    // Updates the status for one or more records received from the teacher.
    List<AttendanceRecordDto> updateAttendanceMarks(List<AttendanceRecordDto> recordsToUpdate);
}