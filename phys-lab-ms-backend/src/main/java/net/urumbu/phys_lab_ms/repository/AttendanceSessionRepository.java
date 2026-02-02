package net.urumbu.phys_lab_ms.repository;

import net.urumbu.phys_lab_ms.entity.AttendanceSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {
    List<AttendanceSession> findByBatch_BatchId(Long batchId);
}