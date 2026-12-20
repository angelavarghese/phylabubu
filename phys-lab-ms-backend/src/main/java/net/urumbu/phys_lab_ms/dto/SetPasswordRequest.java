package net.urumbu.phys_lab_ms.dto;

import lombok.Data;

@Data
public class SetPasswordRequest {
    private String username; // Can be name, email, or ID
    private String role; // student, teacher, or staff
    private String password; // New password to set
    private String oldPassword; // Required when updating an existing password
    private String activationToken; // Required only when setting a password for the first time
}
