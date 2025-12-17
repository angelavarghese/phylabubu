package net.urumbu.phys_lab_ms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BatchDto {
    private Long batchId;
    private String branch;
    private Integer sem;
    private String batchNo;
    private Long teacherId;
}
