package net.urumbu.phys_lab_ms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentDto {
    private Long studentId;
    private String studentEmail;
    private String studentName;
    private String usn;
    private Long batchId;
    private Integer studentSet;
    private String password; // Optional: used only for registration/updates
}
