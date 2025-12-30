package net.urumbu.phys_lab_ms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import net.urumbu.phys_lab_ms.entity.*;

import java.util.Optional;


public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByTeacherName(String teacherName);
    Optional<Teacher> findByTeacherEmail(String teacherEmail);
}
