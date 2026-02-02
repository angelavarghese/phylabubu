package net.urumbu.phys_lab_ms.controller;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.StudentDto;
import net.urumbu.phys_lab_ms.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@AllArgsConstructor
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/public")
    public String publicApi() {
        return "This is a public API";
    }

    // Original mapping: @PostMapping("/addStudent")
    @PostMapping // Recommended mapping: uses the base URL /api/students
    public ResponseEntity<StudentDto> createStudent(@RequestBody StudentDto studentDto) {
        StudentDto saved = studentService.createStudent(studentDto);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // Create multiple students at once
    @PostMapping("/bulk")
    public ResponseEntity<List<StudentDto>> createStudents(@RequestBody List<StudentDto> studentDtos) {
        List<StudentDto> savedStudents = studentDtos.stream()
                .map(studentService::createStudent)
                .toList();
        return new ResponseEntity<>(savedStudents, HttpStatus.CREATED);
    }

    // Get student by ID
    @GetMapping("/{id}")
    public ResponseEntity<StudentDto> getStudentById(@PathVariable("id") Long studentId) {
        StudentDto dto = studentService.getStudentById(studentId);
        return ResponseEntity.ok(dto);
    }

    // Get all students
    @GetMapping
    public ResponseEntity<List<StudentDto>> getAllStudents() {
        List<StudentDto> students = studentService.getAllStudents();
        return ResponseEntity.ok(students);
    }

    // Get students by Batch ID
    @GetMapping("/batch/{batchId}")
    public ResponseEntity<List<StudentDto>> getStudentsByBatchId(@PathVariable Long batchId) {
        List<StudentDto> students = studentService.getStudentsByBatchId(batchId);
        return ResponseEntity.ok(students);
    }

    // Update student
    @PutMapping("/{id}")
    public ResponseEntity<StudentDto> updateStudent(
            @PathVariable Long id,
            @RequestBody StudentDto studentDto) {
        StudentDto updated = studentService.updateStudent(id, studentDto);
        return ResponseEntity.ok(updated);
    }

    // Delete student
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok("Student deleted successfully.");
    }
    
    // Get attendance percentage for a student
    @GetMapping("/{id}/attendance-percentage")
    public ResponseEntity<Map<String, Object>> getAttendancePercentage(@PathVariable("id") Long studentId) {
        Map<String, Object> attendanceStats = studentService.getAttendancePercentage(studentId);
        return ResponseEntity.ok(attendanceStats);
    }
    
    // Get total score for a student
    @GetMapping("/{id}/total-score")
    public ResponseEntity<Map<String, Object>> getTotalScore(@PathVariable("id") Long studentId) {
        Map<String, Object> scoreStats = studentService.getTotalScore(studentId);
        return ResponseEntity.ok(scoreStats);
    }
}
