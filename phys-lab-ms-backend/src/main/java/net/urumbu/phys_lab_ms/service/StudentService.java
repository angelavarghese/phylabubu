package net.urumbu.phys_lab_ms.service;

import net.urumbu.phys_lab_ms.dto.StudentDto;
import java.util.List;

public interface StudentService {

    StudentDto createStudent(StudentDto studentDto);

    StudentDto getStudentById(Long studentId);

    List<StudentDto> getAllStudents();

    List<StudentDto> getStudentsByBatchId(Long batchId);

    StudentDto updateStudent(Long studentId, StudentDto studentDto);

    void deleteStudent(Long studentId);
}
