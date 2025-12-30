package net.urumbu.phys_lab_ms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SetPasswordResponse {
    private boolean success;
    private String message;
}
