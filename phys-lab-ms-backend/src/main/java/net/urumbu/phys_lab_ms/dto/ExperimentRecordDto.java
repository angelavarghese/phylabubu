package net.urumbu.phys_lab_ms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExperimentRecordDto {
    private Long sessionId;
    private Long studentId;
    private Long expId;
    private String status;
    private Integer score;
    private Long verifiedBy;
    private String verifiedAt;
}
