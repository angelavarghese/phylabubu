package net.urumbu.phys_lab_ms.controller;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.NotificationDto;
import net.urumbu.phys_lab_ms.service.AuthzService;
import net.urumbu.phys_lab_ms.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@AllArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;
    private final AuthzService authz;

    @GetMapping
    @PreAuthorize("@authz.canListNotifications(#recipientId, authentication)")
    public List<NotificationDto> getUserNotifications(
            @RequestParam(required = false) Long recipientId,
            Authentication authentication) {
        List<NotificationDto> notifications;
        if (authz.isStaff(authentication) && recipientId == null) {
            notifications = notificationService.getAllNotifications();
        } else {
            Long effectiveRecipientId = recipientId != null
                    ? recipientId : authz.currentUserId(authentication);
            notifications = notificationService.getNotificationsForUser(effectiveRecipientId);
        }
        return notifications.stream()
                .filter(notification -> authz.canReadNotification(notification, authentication))
                .toList();
    }

    @PutMapping("/{id}/read")
    @PreAuthorize("@authz.canAccessNotification(#id, authentication)")
    public void markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
    }

    @DeleteMapping("/clear")
    @PreAuthorize("@authz.canClearNotifications(#recipientId, authentication)")
    public ResponseEntity<Void> clearAllNotifications(
            @RequestParam Long recipientId,
            Authentication authentication) {
        if (authz.isStaff(authentication)) {
            notificationService.clearNotificationsForUser(recipientId);
        } else {
            notificationService.clearNotificationsForUser(
                    recipientId, authz.allowedNotificationTypes(authentication));
        }
        return ResponseEntity.noContent().build();
    }
}