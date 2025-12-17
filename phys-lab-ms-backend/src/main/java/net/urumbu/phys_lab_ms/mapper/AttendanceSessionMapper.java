package net.urumbu.phys_lab_ms.mapper;

import net.urumbu.phys_lab_ms.dto.AttendanceSessionDto;
import net.urumbu.phys_lab_ms.entity.AttendanceSession;
import net.urumbu.phys_lab_ms.entity.Batch;

public class AttendanceSessionMapper {

    // --- MAPPING TO DTO (No change needed) ---
    public static AttendanceSessionDto mapToDto(AttendanceSession aS) {
        if (aS == null) return null;
        return AttendanceSessionDto.builder()
                .sessionId(aS.getSessionId())
                .sessionDate(aS.getSessionDate())
                .batchId(aS.getBatch().getBatchId())
                .build();
    }

    // --- MAPPING TO ENTITY (FIXED: Removing FK object generation) ---
    public static AttendanceSession mapToEntity(AttendanceSessionDto aSDto) {
        if (aSDto == null) return null;

        // BATCH FK LOGIC REMOVED! The Service Layer handles the lookup and setting.

        return AttendanceSession.builder()
                .sessionId(aSDto.getSessionId())
                .sessionDate(aSDto.getSessionDate())
                // .batch(batch) <--- REMOVED FROM BUILDER
                .build();
    }
}