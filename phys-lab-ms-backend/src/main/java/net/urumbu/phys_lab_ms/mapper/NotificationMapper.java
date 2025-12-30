package net.urumbu.phys_lab_ms.mapper;

import net.urumbu.phys_lab_ms.dto.NotificationDto;
import net.urumbu.phys_lab_ms.entity.Notification;

public class NotificationMapper {
    public static NotificationDto mapToDto(Notification notification) {
        return NotificationDto.builder()
                .notifId(notification.getNotifId())
                .recipientId(notification.getRecipientId())
                .message(notification.getMessage())
                .createdAt(notification.getCreatedAt())
                .isRead(notification.isRead())
                .type(notification.getType())
                .build();
    }

    public static Notification mapToEntity(NotificationDto dto) {
        return Notification.builder()
                .notifId(dto.getNotifId())
                .recipientId(dto.getRecipientId())
                .message(dto.getMessage())
                .createdAt(dto.getCreatedAt())
                .isRead(dto.isRead())
                .type(dto.getType())
                .build();
    }
}