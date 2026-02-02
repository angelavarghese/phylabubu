package net.urumbu.phys_lab_ms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_calendar_tokens")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserCalendarToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long userId;
    
    @Column(nullable = false)
    private String role; // student, teacher, staff
    
    @Column(nullable = false)
    private String email;
    
    @Column(nullable = false, length = 1000)
    private String accessToken;
    
    @Column(length = 1000)
    private String refreshToken;
    
    @Column(nullable = false)
    private LocalDateTime expiresAt;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
