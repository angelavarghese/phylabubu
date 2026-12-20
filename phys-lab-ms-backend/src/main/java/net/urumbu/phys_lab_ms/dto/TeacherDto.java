package net.urumbu.phys_lab_ms.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(value = {"role"})
public class TeacherDto {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long teacherId;
    private String teacherName;
    private String teacherEmail;
    private String dept;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password; // Optional: used only for registration/updates
}
