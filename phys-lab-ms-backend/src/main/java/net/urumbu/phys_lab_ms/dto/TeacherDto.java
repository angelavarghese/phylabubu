package net.urumbu.phys_lab_ms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherDto {
    private Long teacherId;
    private String teacherName;
    private String teacherEmail;
    private String dept;
    private String password; // Optional: used only for registration/updates
}
