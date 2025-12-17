package net.urumbu.phys_lab_ms.mapper;

import net.urumbu.phys_lab_ms.dto.BatchDto;
import net.urumbu.phys_lab_ms.entity.Batch;
import net.urumbu.phys_lab_ms.entity.Teacher;

public class BatchMapper {
    public static BatchDto mapToDto(Batch batch) {
        if (batch == null) return null;

        return BatchDto.builder()
                .batchId(batch.getBatchId())
                .branch(batch.getBranch())
                .sem(batch.getSem())
                .batchNo(batch.getBatchNo())
                .teacherId(batch.getTeacher() != null ? batch.getTeacher().getTeacherId() : null)
                .build();
    }

    public static Batch mapToEntity(BatchDto batchDto) {
        if (batchDto == null) return null;

        Teacher teacher = null;
        if(batchDto.getTeacherId() != null) {
            teacher = new Teacher();
            teacher.setTeacherId(batchDto.getTeacherId());
        }

        return Batch.builder()
                .batchId(batchDto.getBatchId())
                .branch(batchDto.getBranch())
                .sem(batchDto.getSem())
                .batchNo(batchDto.getBatchNo())
                .teacher(teacher)
                .build();
    }
}
