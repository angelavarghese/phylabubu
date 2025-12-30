package net.urumbu.phys_lab_ms.mapper;

import net.urumbu.phys_lab_ms.dto.StudentDto;
import net.urumbu.phys_lab_ms.entity.Batch;
import net.urumbu.phys_lab_ms.entity.Student;

public class StudentMapper {
    public static StudentDto mapToDto(Student student) {
        if (student == null) return null;
        return StudentDto.builder()
                .studentId(student.getStudentId())
                .studentName(student.getStudentName())
                .studentEmail(student.getStudentEmail())
                .usn(student.getUsn())
                .studentSet(student.getStudentSet())
                .batchId(student.getBatch() != null ? student.getBatch().getBatchId() : null)
                .build();
    }

    public static Student mapToEntity(StudentDto studentDto) {
        if (studentDto == null) return null;

        Batch batch = null;
        if (studentDto.getBatchId() != null) {
            batch = new Batch();
            batch.setBatchId(studentDto.getBatchId());
        }

        Student student = new Student();
        if (studentDto.getStudentId() != null) {
            student.setStudentId(studentDto.getStudentId());
        }

        return Student.builder()
//                .studentId(studentDto.getStudentId())
                .studentName((studentDto.getStudentName()))
                .studentEmail((studentDto.getStudentEmail()))
                .usn(studentDto.getUsn())
                .studentSet(studentDto.getStudentSet())
                .password(studentDto.getPassword()) // May be null for bulk imports
                .batch(batch)
                .build();
    }
}
