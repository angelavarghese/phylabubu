package net.urumbu.phys_lab_ms.controller;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.TeacherDto;
import net.urumbu.phys_lab_ms.service.AuthzService;
import net.urumbu.phys_lab_ms.service.TeacherService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor // Injects the service dependency
@RequestMapping("/api/teachers") // Base URL for all endpoints in this controller
public class TeacherController {

    private final TeacherService teacherService;
    private final AuthzService authz;

    // 1. Create Teacher (POST)
    // URL: POST http://localhost:8080/api/teachers
    @PostMapping("/createTeacher") // <-- MAPPING ADJUSTED TO YOUR REQUIRED PATH
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<TeacherDto> createTeacher(@RequestBody TeacherDto teacherDto) {
        TeacherDto saved = teacherService.createTeacher(teacherDto);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<List<TeacherDto>> createStudents(@RequestBody List<TeacherDto> teacherDtos) {
        List<TeacherDto> savedTeachers = teacherDtos.stream()
                .map(teacherService::createTeacher)
                .toList();
        return new ResponseEntity<>(savedTeachers, HttpStatus.CREATED);
    }

    // 2. Get Teacher by ID (READ - Single)
    // URL: GET http://localhost:8080/api/teachers/{id}
    @GetMapping("/{id}")
    @PreAuthorize("@authz.canAccessTeacher(#teacherId, authentication)")
    public ResponseEntity<TeacherDto> getTeacherById(@PathVariable("id") Long teacherId) {
        TeacherDto dto = teacherService.getTeacherById(teacherId);
        return ResponseEntity.ok(dto); // Returns 200 OK
    }

    // 3. Get All Teachers (READ - All)
    // URL: GET http://localhost:8080/api/teachers
    @GetMapping
    @PreAuthorize("hasAnyRole('STAFF', 'TEACHER')")
    public ResponseEntity<List<TeacherDto>> getAllTeachers(Authentication authentication) {
        List<TeacherDto> teachers = teacherService.getAllTeachers();
        if (authz.isTeacher(authentication)) {
            teachers = teachers.stream()
                    .filter(teacher -> authz.isSelf(teacher.getTeacherId(), authentication))
                    .toList();
        }
        return ResponseEntity.ok(teachers); // Returns 200 OK
    }

    // 4. Update Teacher (PUT)
    // URL: PUT http://localhost:8080/api/teachers/{id}
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<TeacherDto> updateTeacher(
            @PathVariable Long id,
            @RequestBody TeacherDto teacherDto) {
        TeacherDto updated = teacherService.updateTeacher(id, teacherDto);
        return ResponseEntity.ok(updated); // Returns 200 OK
    }

    // 5. Delete Teacher (DELETE)
    // URL: DELETE http://localhost:8080/api/teachers/{id}
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<String> deleteTeacher(@PathVariable Long id) {
        teacherService.deleteTeacher(id);
        return ResponseEntity.ok("Teacher deleted successfully."); // Returns 200 OK
    }
}