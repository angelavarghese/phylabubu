package net.urumbu.phys_lab_ms.mapper;

import net.urumbu.phys_lab_ms.dto.ExperimentRecordDto;
import net.urumbu.phys_lab_ms.entity.AttendanceSession;
import net.urumbu.phys_lab_ms.entity.ExperimentList;
import net.urumbu.phys_lab_ms.entity.ExperimentRecord;
import net.urumbu.phys_lab_ms.entity.Student;

public class ExperimentRecordMapper {
    public static ExperimentRecordDto mapToDto (ExperimentRecord eR) {
        if (eR == null) return null;
        return ExperimentRecordDto.builder()
                .sessionId(eR.getAttendanceSession().getSessionId())
                .status(eR.getStatus())
                .expId(eR.getExperimentList().getExpId())
                .studentId(eR.getStudent().getStudentId())
                .score(eR.getScore())
                .verifiedBy(eR.getVerifiedBy())
                .verifiedAt(eR.getVerifiedAt() != null ? eR.getVerifiedAt().toString() : null)
                .build();
    }

    public static ExperimentRecord mapToEntity (ExperimentRecordDto erDto) {
        if (erDto == null) return null;

        AttendanceSession aS = null;
        if (erDto.getSessionId() != null) {
            aS = new AttendanceSession();
            aS.setSessionId(erDto.getSessionId());
        }

        ExperimentList experimentList = null;
        if (erDto.getExpId() != null) {
            experimentList = new ExperimentList();
            experimentList.setExpId(erDto.getExpId());
        }

        Student student = null;
        if (erDto.getStudentId() != null) {
            student = new Student();
            student.setStudentId(erDto.getStudentId());
        }

        return ExperimentRecord.builder()
                .status(erDto.getStatus())
                .student(student)
                .experimentList(experimentList)
                .attendanceSession(aS)
            .score(erDto.getScore())
            .verifiedBy(erDto.getVerifiedBy())
            .verifiedAt(erDto.getVerifiedAt() != null ? java.time.LocalDateTime.parse(erDto.getVerifiedAt()) : null)
                .build();
    }
}
