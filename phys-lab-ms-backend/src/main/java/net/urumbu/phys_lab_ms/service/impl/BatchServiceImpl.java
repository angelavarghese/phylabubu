package net.urumbu.phys_lab_ms.service.impl;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.BatchDto;
import net.urumbu.phys_lab_ms.entity.Batch;
import net.urumbu.phys_lab_ms.entity.Teacher;
import net.urumbu.phys_lab_ms.exception.ResourceNotFoundException;
import net.urumbu.phys_lab_ms.mapper.BatchMapper;
import net.urumbu.phys_lab_ms.repository.BatchRepository;
import net.urumbu.phys_lab_ms.repository.TeacherRepository; // Required for FK lookup
import net.urumbu.phys_lab_ms.service.BatchService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class BatchServiceImpl implements BatchService {

    private final BatchRepository batchRepository;
    private final TeacherRepository teacherRepository; // Dependency for FK lookup

    @Override
    public BatchDto createBatch(BatchDto batchDto) {

        // 1. Foreign Key Lookup: Find the Teacher entity
        Teacher teacher = teacherRepository.findById(batchDto.getTeacherId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Teacher ID not found: " + batchDto.getTeacherId()));

        // 2. Map and set FK relationship
        Batch batch = BatchMapper.mapToEntity(batchDto);
        batch.setTeacher(teacher); // Assuming Batch entity has setTeacher()

        // 3. Save
        Batch saved = batchRepository.save(batch);
        return BatchMapper.mapToDto(saved);
    }

    @Override
    @Transactional
    public List<BatchDto> createBatches(List<BatchDto> batchDtos) {
        List<Batch> entitiesToSave = batchDtos.stream()
                .map(dto -> {
                    Teacher teacher = teacherRepository.findById(dto.getTeacherId())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException("Teacher ID not found: " + dto.getTeacherId()));
                    Batch batch = BatchMapper.mapToEntity(dto);
                    batch.setTeacher(teacher);
                    return batch;
                })
                .toList();

        List<Batch> savedEntities = batchRepository.saveAll(entitiesToSave);
        return savedEntities.stream()
                .map(BatchMapper::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public BatchDto getBatchById(Long batchId) {
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Batch ID not found: " + batchId));
        return BatchMapper.mapToDto(batch);
    }

    @Override
    public List<BatchDto> getAllBatches() {
        return batchRepository.findAll()
                .stream()
                .map(BatchMapper::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public BatchDto updateBatch(Long batchId, BatchDto updatedDto) {
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Batch ID not found: " + batchId));

        // 1. Update core fields
        batch.setBatchNo(updatedDto.getBatchNo());
        batch.setBranch(updatedDto.getBranch());
        batch.setSem(updatedDto.getSem());

        // 2. Foreign Key Update: If teacherId is present in DTO, update the relationship
        if (updatedDto.getTeacherId() != null) {
            Teacher teacher = teacherRepository.findById(updatedDto.getTeacherId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Teacher ID not found: " + updatedDto.getTeacherId()));
            batch.setTeacher(teacher);
        }

        Batch saved = batchRepository.save(batch);
        return BatchMapper.mapToDto(saved);
    }

    @Override
    public void deleteBatch(Long batchId) {
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Batch ID not found: " + batchId));
        batchRepository.delete(batch);
    }
}