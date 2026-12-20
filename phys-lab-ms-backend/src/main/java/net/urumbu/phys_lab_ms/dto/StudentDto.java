package net.urumbu.phys_lab_ms.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(value = {"role"})
public class StudentDto {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long studentId;
    private String studentEmail;
    private String studentName;
    private String usn;
    private Long batchId;
    private Integer studentSet;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password; // Optional: used only for registration/updates
}
