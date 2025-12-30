package net.urumbu.phys_lab_ms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import net.urumbu.phys_lab_ms.entity.*;

import java.util.List;
import java.util.Optional;


public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByBatch(Batch batch);
    Optional<Student> findByStudentName(String studentName);
    Optional<Student> findByStudentEmail(String studentEmail);
}
