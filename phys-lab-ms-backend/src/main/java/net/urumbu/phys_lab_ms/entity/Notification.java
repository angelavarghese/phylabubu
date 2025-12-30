package net.urumbu.phys_lab_ms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name="Notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long notifId;
    @Column(name = "recipient_id", nullable = false)
    private Long recipientId; // Teacher ID
    private String message;
    private LocalDateTime createdAt;
    private boolean isRead;
    private String type; // e.g., "EXPERIMENT_COMPLETED"
}