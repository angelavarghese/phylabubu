package net.urumbu.phys_lab_ms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import net.urumbu.phys_lab_ms.entity.*;

public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {}
