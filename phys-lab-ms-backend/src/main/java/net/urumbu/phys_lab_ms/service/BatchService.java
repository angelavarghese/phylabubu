package net.urumbu.phys_lab_ms.service;

import net.urumbu.phys_lab_ms.dto.BatchDto;
import java.util.List;

public interface BatchService {
    BatchDto createBatch(BatchDto batchDto);
    List<BatchDto> createBatches(List<BatchDto> batchDtos);
    BatchDto getBatchById(Long batchId);
    List<BatchDto> getAllBatches();
    BatchDto updateBatch(Long batchId, BatchDto batchDto);
    void deleteBatch(Long batchId);
}