package net.urumbu.phys_lab_ms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalendarEventDto {
    private Long id;
    private String type;
    private Long batchId;
    private String title;
    private String description;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private Long createdByTeacherId;
    private String googleEventId;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
