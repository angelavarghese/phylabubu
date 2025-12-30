package net.urumbu.phys_lab_ms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {
    private Long notifId;
    private Long recipientId;
    private String message;
    private LocalDateTime createdAt;
    private boolean isRead;
    private String type;
}