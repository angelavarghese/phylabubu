package net.urumbu.phys_lab_ms.service.impl;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.TeacherDto;
import net.urumbu.phys_lab_ms.entity.Teacher;
import net.urumbu.phys_lab_ms.exception.ResourceNotFoundException;
import net.urumbu.phys_lab_ms.mapper.TeacherMapper;
import net.urumbu.phys_lab_ms.repository.TeacherRepository;
import net.urumbu.phys_lab_ms.service.TeacherService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;

    @Override
    public TeacherDto createTeacher(TeacherDto teacherDto) {
        Teacher teacher = TeacherMapper.mapToEntity(teacherDto);
        Teacher saved = teacherRepository.save(teacher);
        return TeacherMapper.mapToDto(saved);
    }

    @Override
    public TeacherDto getTeacherById(Long teacherId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Teacher ID not found: " + teacherId));
        return TeacherMapper.mapToDto(teacher);
    }

    @Override
    public List<TeacherDto> getAllTeachers() {
        return teacherRepository.findAll()
                .stream()
                .map(TeacherMapper::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public TeacherDto updateTeacher(Long teacherId, TeacherDto updatedDto) {

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Teacher ID not found: " + teacherId));

        teacher.setTeacherName(updatedDto.getTeacherName());
        teacher.setTeacherEmail(updatedDto.getTeacherEmail());
        teacher.setDept(updatedDto.getDept());

        Teacher saved = teacherRepository.save(teacher);
        return TeacherMapper.mapToDto(saved);
    }

    @Override
    public void deleteTeacher(Long teacherId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Teacher ID not found: " + teacherId));
        teacherRepository.delete(teacher);
    }

    // NOTE: If you later decide to implement a method like
    // getTeachersByDept(String deptName), you would need to add a
    // findByDept(String dept) method to your TeacherRepository.
}