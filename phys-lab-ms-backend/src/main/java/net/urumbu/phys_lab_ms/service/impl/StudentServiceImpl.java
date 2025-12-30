package net.urumbu.phys_lab_ms.service.impl;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.StudentDto;
import net.urumbu.phys_lab_ms.entity.Batch;
import net.urumbu.phys_lab_ms.entity.Student;
import net.urumbu.phys_lab_ms.exception.ResourceNotFoundException;
import net.urumbu.phys_lab_ms.mapper.StudentMapper;
import net.urumbu.phys_lab_ms.repository.BatchRepository;
import net.urumbu.phys_lab_ms.repository.StudentRepository;
import net.urumbu.phys_lab_ms.service.StudentService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final BatchRepository batchRepository;

    @Override
    public StudentDto createStudent(StudentDto studentDto) {

        Student student = StudentMapper.mapToEntity(studentDto);

        Batch batch = batchRepository.findById(studentDto.getBatchId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Batch ID not found: " + studentDto.getBatchId()));

        student.setBatch(batch);

        Student saved = studentRepository.save(student);
        return StudentMapper.mapToDto(saved);
    }

    @Override
    public StudentDto getStudentById(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student ID not found: " + studentId));
        return StudentMapper.mapToDto(student);
    }

    @Override
    public List<StudentDto> getAllStudents() {
        return studentRepository.findAll()
                .stream()
                .map(StudentMapper::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<StudentDto> getStudentsByBatchId(Long batchId) {
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Batch ID not found: " + batchId));

        return studentRepository.findByBatch(batch)
                .stream()
                .map(StudentMapper::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public StudentDto updateStudent(Long studentId, StudentDto updatedDto) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student ID not found: " + studentId));

        student.setStudentName(updatedDto.getStudentName());
        student.setUsn(updatedDto.getUsn());
        student.setStudentSet(updatedDto.getStudentSet());
        

        if (updatedDto.getBatchId() != null) {
            Batch batch = batchRepository.findById(updatedDto.getBatchId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Batch ID not found: " + updatedDto.getBatchId()));
            student.setBatch(batch);
        }

        Student saved = studentRepository.save(student);
        return StudentMapper.mapToDto(saved);
    }

    @Override
    public void deleteStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student ID not found: " + studentId));
        studentRepository.delete(student);
    }
}
