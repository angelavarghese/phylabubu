package net.urumbu.phys_lab_ms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaffDto {
    private Long staffId;
    private String staffName;
    private String staffEmail;
    private String password; // Optional: used only for registration/updates
}
