package net.urumbu.phys_lab_ms.service.impl;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.ExperimentListDto;
import net.urumbu.phys_lab_ms.entity.ExperimentList;
import net.urumbu.phys_lab_ms.exception.ResourceNotFoundException;
import net.urumbu.phys_lab_ms.mapper.ExperimentListMapper;
import net.urumbu.phys_lab_ms.repository.ExperimentListRepository;
import net.urumbu.phys_lab_ms.service.ExperimentListService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Import needed for bulk save

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ExperimentListServiceImpl implements ExperimentListService {

    private final ExperimentListRepository experimentListRepository;

    // --- SINGLE CREATE ---
    @Override
    public ExperimentListDto createExperiment(ExperimentListDto experimentListDto) {
        ExperimentList experiment = ExperimentListMapper.mapToEntity(experimentListDto);
        ExperimentList saved = experimentListRepository.save(experiment);
        return ExperimentListMapper.mapToDto(saved);
    }

    // --- BULK CREATE ---
    // The @Transactional annotation is good practice for bulk operations,
    // ensuring atomicity (all succeed or all fail).
    @Override
    @Transactional
    public List<ExperimentListDto> createExperiments(List<ExperimentListDto> experimentListDtos) {

        // 1. Convert DTOs to Entities
        List<ExperimentList> entitiesToSave = experimentListDtos.stream()
                .map(ExperimentListMapper::mapToEntity)
                .toList();

        // 2. Save all entities in one batch operation (JPA saveAll)
        List<ExperimentList> savedEntities = experimentListRepository.saveAll(entitiesToSave);

        // 3. Convert saved Entities back to DTOs for the response
        return savedEntities.stream()
                .map(ExperimentListMapper::mapToDto)
                .collect(Collectors.toList());
    }

    // --- READ BY ID ---
    @Override
    public ExperimentListDto getExperimentById(Long experimentId) {
        ExperimentList experiment = experimentListRepository.findById(experimentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Experiment ID not found: " + experimentId));
        return ExperimentListMapper.mapToDto(experiment);
    }

    // --- READ ALL ---
    @Override
    public List<ExperimentListDto> getAllExperiments() {
        return experimentListRepository.findAll()
                .stream()
                .map(ExperimentListMapper::mapToDto)
                .collect(Collectors.toList());
    }

    // --- UPDATE ---
    @Override
    public ExperimentListDto updateExperiment(Long experimentId, ExperimentListDto updatedDto) {
        ExperimentList experiment = experimentListRepository.findById(experimentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Experiment ID not found: " + experimentId));

        // Assuming DTO fields map to Entity fields
        experiment.setApparatusList(updatedDto.getApparatusList());
        experiment.setDescription(updatedDto.getDescription());
        experiment.setExpName(updatedDto.getExpName());
        experiment.setVideoLink(updatedDto.getVideoLink());
        experiment.setExpSet(updatedDto.getExpSet());

        ExperimentList saved = experimentListRepository.save(experiment);
        return ExperimentListMapper.mapToDto(saved);
    }

    // --- DELETE ---
    @Override
    public void deleteExperiment(Long experimentId) {
        ExperimentList experiment = experimentListRepository.findById(experimentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Experiment ID not found: " + experimentId));
        experimentListRepository.delete(experiment);
    }
}