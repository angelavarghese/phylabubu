package net.urumbu.phys_lab_ms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintDto {
    private Long complaintId;
    private Long studentId;
    private Long sessionId;
    private String apparatusName;
    private String description;
    private LocalDateTime complaintDate;
    private String status;
    private Long resolvedBy;
}
