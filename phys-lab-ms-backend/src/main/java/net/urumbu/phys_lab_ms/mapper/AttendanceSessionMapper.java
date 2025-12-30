package net.urumbu.phys_lab_ms.mapper;

import net.urumbu.phys_lab_ms.dto.AttendanceSessionDto;
import net.urumbu.phys_lab_ms.entity.AttendanceSession;

public class AttendanceSessionMapper {

    public static AttendanceSessionDto mapToDto(AttendanceSession session) {
        return AttendanceSessionDto.builder()
                .sessionId(session.getSessionId())
                .batchId(session.getBatch() != null ? session.getBatch().getBatchId() : null)
                .sessionDate(session.getSessionDate())
                .startTime(session.getStartTime())
                .endTime(session.getEndTime())
                .build();
    }

    public static AttendanceSession mapToEntity(AttendanceSessionDto sessionDto) {
        return AttendanceSession.builder()
                .sessionId(sessionDto.getSessionId())
                .sessionDate(sessionDto.getSessionDate())
                .startTime(sessionDto.getStartTime())
                .endTime(sessionDto.getEndTime())
                .build();
    }
}