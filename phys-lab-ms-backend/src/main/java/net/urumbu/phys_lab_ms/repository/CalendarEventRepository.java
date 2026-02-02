package net.urumbu.phys_lab_ms.repository;

import net.urumbu.phys_lab_ms.entity.CalendarEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CalendarEventRepository extends JpaRepository<CalendarEvent, Long> {
    List<CalendarEvent> findByBatchIdAndStatus(Long batchId, String status);
    List<CalendarEvent> findByCreatedByTeacherIdAndStatus(Long teacherId, String status);
}
