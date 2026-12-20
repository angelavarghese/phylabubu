package net.urumbu.phys_lab_ms.mapper;

import net.urumbu.phys_lab_ms.dto.BatchDto;
import net.urumbu.phys_lab_ms.entity.Batch;
import net.urumbu.phys_lab_ms.entity.Teacher;

public class BatchMapper {

    public static BatchDto mapToDto(Batch batch) {
        if (batch == null) return null;

        // FIX: Call builder() statically on the Class, not an instance
        return BatchDto.builder()
                .batchId(batch.getBatchId())
                .batchNo(batch.getBatchNo())
                .branch(batch.getBranch())
                .sem(batch.getSem())
                // Safe check for the nested Teacher object
                .teacherId(batch.getTeacher() != null ? batch.getTeacher().getTeacherId() : null)
                .build();
    }

    public static Batch mapToEntity(BatchDto batchDto) {
        if (batchDto == null) return null;

        // Using Builder for the Entity as well for consistency
        Batch batch = new Batch();
        batch.setBatchId(batchDto.getBatchId());
        batch.setBatchNo(batchDto.getBatchNo());
        batch.setBranch(batchDto.getBranch());
        batch.setSem(batchDto.getSem());

        // IMPORTANT: JPA usually requires a Teacher object, not just a Long ID.
        // If your Batch entity has a 'private Teacher teacher' field:
        if (batchDto.getTeacherId() != null) {
            Teacher teacher = new Teacher();
            teacher.setTeacherId(batchDto.getTeacherId());
            batch.setTeacher(teacher);
        }

        return batch;
    }
}