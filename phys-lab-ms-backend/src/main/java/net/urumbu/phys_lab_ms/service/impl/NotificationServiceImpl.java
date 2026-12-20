package net.urumbu.phys_lab_ms.service.impl;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.NotificationDto;
import net.urumbu.phys_lab_ms.entity.Notification;
import net.urumbu.phys_lab_ms.mapper.NotificationMapper;
import net.urumbu.phys_lab_ms.repository.NotificationRepository;
import net.urumbu.phys_lab_ms.service.NotificationService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;

    @Override
    public NotificationDto createNotification(Long recipientId, String message, String type) {
        Notification notification = Notification.builder()
                .recipientId(recipientId)
                .message(message)
                .type(type)
                .createdAt(LocalDateTime.now())
                .isRead(false)
                .build();
        Notification saved = notificationRepository.save(notification);
        return NotificationMapper.mapToDto(saved);
    }

    @Override
    public List<NotificationDto> getNotificationsForUser(Long userId) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId).stream()
                .map(NotificationMapper::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<NotificationDto> getAllNotifications() {
        return notificationRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(NotificationMapper::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }

    @Override
    @Transactional
    public void clearNotificationsForUser(Long recipientId) {
        notificationRepository.deleteByRecipientId(recipientId);
    }

    @Override
    @Transactional
    public void clearNotificationsForUser(Long recipientId, List<String> types) {
        if (types != null && !types.isEmpty()) {
            notificationRepository.deleteByRecipientIdAndTypeIn(recipientId, types);
        }
    }
}