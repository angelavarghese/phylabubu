package net.urumbu.phys_lab_ms.service;

import net.urumbu.phys_lab_ms.dto.NotificationDto;
import java.util.List;

public interface NotificationService {
    NotificationDto createNotification(Long recipientId, String message, String type);
    List<NotificationDto> getNotificationsForUser(Long userId);
    List<NotificationDto> getAllNotifications();
    void markAsRead(Long notificationId);
    void clearNotificationsForUser(Long recipientId);
    void clearNotificationsForUser(Long recipientId, List<String> types);

}