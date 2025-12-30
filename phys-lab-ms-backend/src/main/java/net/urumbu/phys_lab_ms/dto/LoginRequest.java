package net.urumbu.phys_lab_ms.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username; // Can be name or email
    private String password;
    private String role; // "student", "teacher", or "staff"
}
