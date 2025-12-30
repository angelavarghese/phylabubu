package net.urumbu.phys_lab_ms.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {
    private String token;
    private String role;
    private Long id;
    private String name;
    private String email;
}
