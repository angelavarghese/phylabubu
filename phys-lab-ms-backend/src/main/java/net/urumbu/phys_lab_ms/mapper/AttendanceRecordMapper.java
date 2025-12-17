package net.urumbu.phys_lab_ms.mapper;

import net.urumbu.phys_lab_ms.dto.AttendanceRecordDto;
import net.urumbu.phys_lab_ms.entity.AttendanceRecord;
import net.urumbu.phys_lab_ms.entity.AttendanceRecordId;
import net.urumbu.phys_lab_ms.entity.AttendanceSession;
import net.urumbu.phys_lab_ms.entity.Student;

public class AttendanceRecordMapper {

    // --- MAPPING FROM ENTITY TO DTO (For Display/GET Requests) ---
    public static AttendanceRecordDto mapToDto(AttendanceRecord aR) {
        if (aR == null) return null;

        Student student = aR.getStudent();

        return AttendanceRecordDto.builder()
                .status(aR.getStatus())
                .sessionId(aR.getAttendanceSession().getSessionId())
                .studentId(aR.getStudent().getStudentId())
                // FIX: Infer studentName from the Student entity relationship
                .studentName(student != null ? student.getStudentName() : null)
                .build();
    }

    // --- MAPPING FROM DTO TO ENTITY (For Update/PUT Requests) ---
    public static AttendanceRecord mapToEntity(AttendanceRecordDto aRDto) {
        if (aRDto == null) return null;

        // 1. Prepare FK entities (only IDs are set for Hibernate)
        AttendanceSession aS = null;
        if (aRDto.getSessionId() != null) {
            aS = new AttendanceSession();
            aS.setSessionId(aRDto.getSessionId());
        }

        Student student = null;
        if (aRDto.getStudentId() != null) {
            student = new Student();
            student.setStudentId(aRDto.getStudentId());
        }

        // 2. FIX: Create the AttendanceRecordId (Composite Key)
        AttendanceRecordId compositeId = null;
        if (aRDto.getSessionId() != null && aRDto.getStudentId() != null) {
            compositeId = new AttendanceRecordId();
            compositeId.setSessionId(aRDto.getSessionId());
            compositeId.setStudentId(aRDto.getStudentId());
        }

        return AttendanceRecord.builder()
                .id(compositeId) // Set the composite key
                .status(aRDto.getStatus())
                .attendanceSession(aS)
                .student(student)
                .build();
    }
}