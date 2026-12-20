package net.urumbu.phys_lab_ms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceSessionDto {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long sessionId;
    private Long batchId;
    private LocalDate sessionDate;
    private LocalTime startTime;
    private LocalTime endTime;
}
