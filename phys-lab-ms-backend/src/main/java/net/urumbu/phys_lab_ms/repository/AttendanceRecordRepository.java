package net.urumbu.phys_lab_ms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import net.urumbu.phys_lab_ms.entity.*;

import java.util.List;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, AttendanceRecordId> {

    List<AttendanceRecord> findByAttendanceSession(AttendanceSession attendanceSession);
    
    // Derived queries for service layer convenience
    List<AttendanceRecord> findByStudent_StudentId(Long studentId);

    List<AttendanceRecord> findByAttendanceSession_SessionId(Long sessionId);
}
