package net.urumbu.phys_lab_ms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import net.urumbu.phys_lab_ms.entity.ExperimentRecord;
import net.urumbu.phys_lab_ms.entity.ExperimentRecordId;
import java.util.List;

public interface ExperimentRecordRepository extends JpaRepository<ExperimentRecord, ExperimentRecordId> {

    // NEW: Method to find all records by the session component of the composite key.
    // JPA will automatically look into the ExperimentRecordId and use the 'sessionId' field.
    List<ExperimentRecord> findByIdSessionId(Long sessionId);
    
    // Find records by the student component of the composite key
    List<ExperimentRecord> findByIdStudentId(Long studentId);
}