package net.urumbu.phys_lab_ms.mapper;

import net.urumbu.phys_lab_ms.dto.TeacherDto;
import net.urumbu.phys_lab_ms.entity.Teacher;

public class TeacherMapper {

    public static TeacherDto mapToDto(Teacher teacher) {
        if (teacher == null) return null;

        return TeacherDto.builder()
                .teacherId(teacher.getTeacherId())
                .teacherName(teacher.getTeacherName())
                .teacherEmail(teacher.getTeacherEmail())
                .dept(teacher.getDept())
                .build();
    }

    public static Teacher mapToEntity(TeacherDto dto) {
        if (dto == null) return null;
        return Teacher.builder()
//                .teacherId(dto.getTeacherId())           // keep existing ID during update
                .teacherName(dto.getTeacherName())
                .teacherEmail(dto.getTeacherEmail())
                .dept(dto.getDept())
                .password(dto.getPassword()) // May be null for bulk imports
                .build();
    }
}
