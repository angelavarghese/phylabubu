package net.urumbu.phys_lab_ms.service.impl;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.BatchDto;
import net.urumbu.phys_lab_ms.entity.Batch;
import net.urumbu.phys_lab_ms.entity.Teacher;
import net.urumbu.phys_lab_ms.exception.ResourceNotFoundException;
import net.urumbu.phys_lab_ms.mapper.BatchMapper;
import net.urumbu.phys_lab_ms.repository.BatchRepository;
import net.urumbu.phys_lab_ms.repository.TeacherRepository;
import net.urumbu.phys_lab_ms.service.BatchService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class BatchServiceImpl implements BatchService {

    private final BatchRepository batchRepository;
    private final TeacherRepository teacherRepository;

    @Override
    @Transactional
    public BatchDto createBatch(BatchDto batchDto) {
        Batch batch = BatchMapper.mapToEntity(batchDto);

        if (batchDto.getTeacherId() != null) {
            Teacher teacher = teacherRepository.findById(batchDto.getTeacherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + batchDto.getTeacherId()));
            batch.setTeacher(teacher);
        }

        Batch savedBatch = batchRepository.save(batch);
        return BatchMapper.mapToDto(savedBatch);
    }

    // Implementation for Bulk Add
    @Override
    @Transactional
    public List<BatchDto> createBatches(List<BatchDto> batchDtos) {
        return batchDtos.stream()
                .map(this::createBatch)
                .collect(Collectors.toList());
    }

    @Override
    public BatchDto getBatchById(Long batchId) {
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found with id: " + batchId));
        return BatchMapper.mapToDto(batch);
    }

    @Override
    public List<BatchDto> getAllBatches() {
        return batchRepository.findAll().stream()
                .map(BatchMapper::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BatchDto updateBatch(Long batchId, BatchDto batchDto) {
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found with id: " + batchId));

        batch.setBatchNo(batchDto.getBatchNo());
        batch.setBranch(batchDto.getBranch());
        batch.setSem(batchDto.getSem());

        if (batchDto.getTeacherId() != null) {
            Teacher teacher = teacherRepository.findById(batchDto.getTeacherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + batchDto.getTeacherId()));
            batch.setTeacher(teacher);
        }

        Batch updatedBatch = batchRepository.save(batch);
        return BatchMapper.mapToDto(updatedBatch);
    }

    @Override
    @Transactional
    public void deleteBatch(Long batchId) {
        batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found with id: " + batchId));
        batchRepository.deleteById(batchId);
    }
}