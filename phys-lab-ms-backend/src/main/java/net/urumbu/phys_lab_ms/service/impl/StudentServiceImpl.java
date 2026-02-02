package net.urumbu.phys_lab_ms.service.impl;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.StudentDto;
import net.urumbu.phys_lab_ms.entity.AttendanceRecord;
import net.urumbu.phys_lab_ms.entity.Batch;
import net.urumbu.phys_lab_ms.entity.ExperimentRecord;
import net.urumbu.phys_lab_ms.entity.Student;
import net.urumbu.phys_lab_ms.exception.ResourceNotFoundException;
import net.urumbu.phys_lab_ms.mapper.StudentMapper;
import net.urumbu.phys_lab_ms.repository.AttendanceRecordRepository;
import net.urumbu.phys_lab_ms.repository.BatchRepository;
import net.urumbu.phys_lab_ms.repository.ExperimentRecordRepository;
import net.urumbu.phys_lab_ms.repository.StudentRepository;
import net.urumbu.phys_lab_ms.service.StudentService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final BatchRepository batchRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final ExperimentRecordRepository experimentRecordRepository;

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
    
    @Override
    public Map<String, Object> getAttendancePercentage(Long studentId) {
        // Verify student exists
        studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student ID not found: " + studentId));
        
        // Get all attendance records for this student
        List<AttendanceRecord> records = attendanceRecordRepository.findByStudent_StudentId(studentId);
        
        long totalSessions = records.size();
        long presentCount = records.stream()
                .filter(record -> "PRESENT".equalsIgnoreCase(record.getStatus()))
                .count();
        long absentCount = records.stream()
                .filter(record -> "ABSENT".equalsIgnoreCase(record.getStatus()))
                .count();
        
        double percentage = totalSessions > 0 ? (presentCount * 100.0) / totalSessions : 0.0;
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalSessions", totalSessions);
        result.put("presentCount", presentCount);
        result.put("absentCount", absentCount);
        result.put("attendancePercentage", Math.round(percentage * 100.0) / 100.0);
        
        return result;
    }
    
    @Override
    public Map<String, Object> getTotalScore(Long studentId) {
        // Verify student exists
        studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student ID not found: " + studentId));
        
        // Get all experiment records for this student
        List<ExperimentRecord> records = experimentRecordRepository.findByIdStudentId(studentId);
        
        long totalExperiments = records.size();
        long verifiedCount = records.stream()
                .filter(record -> "VERIFIED".equalsIgnoreCase(record.getStatus()))
                .count();
        
        int totalScore = records.stream()
                .filter(record -> record.getScore() != null)
                .mapToInt(ExperimentRecord::getScore)
                .sum();
        
        double averageScore = verifiedCount > 0 ? 
            records.stream()
                .filter(record -> "VERIFIED".equalsIgnoreCase(record.getStatus()) && record.getScore() != null)
                .mapToInt(ExperimentRecord::getScore)
                .average()
                .orElse(0.0) : 0.0;
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalExperiments", totalExperiments);
        result.put("verifiedCount", verifiedCount);
        result.put("totalScore", totalScore);
        result.put("averageScore", Math.round(averageScore * 100.0) / 100.0);
        
        return result;
    }
}
