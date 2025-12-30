package net.urumbu.phys_lab_ms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExperimentListDto {
    private Long expId;
    private String expName;
    private String description;
    private String videoLink;
    private String apparatusList;
    private Integer expSet;
}
