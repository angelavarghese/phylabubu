package net.urumbu.phys_lab_ms.service;

import net.urumbu.phys_lab_ms.dto.ExperimentListDto;
import java.util.List;

public interface ExperimentListService {

    ExperimentListDto createExperiment(ExperimentListDto experimentListDto);

    // Bulk operation method: accepts a list of DTOs
    List<ExperimentListDto> createExperiments(List<ExperimentListDto> experimentListDtos);

    ExperimentListDto getExperimentById(Long experimentId);

    List<ExperimentListDto> getAllExperiments();

    ExperimentListDto updateExperiment(Long experimentId, ExperimentListDto updatedDto);

    void deleteExperiment(Long experimentId);
}