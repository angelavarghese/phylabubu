package net.urumbu.phys_lab_ms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import net.urumbu.phys_lab_ms.entity.*;

import java.util.List;


public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByBatch(Batch batch);
}
