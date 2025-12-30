package net.urumbu.phys_lab_ms.controller;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.NotificationDto;
import net.urumbu.phys_lab_ms.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@AllArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping
    public List<NotificationDto> getUserNotifications(@RequestParam(required = false) Long recipientId) {
        if (recipientId == null) {
            // Handle the case where recipientId is not provided
            return Collections.emptyList();
        }
        return notificationService.getNotificationsForUser(recipientId);
    }


    @PutMapping("/{id}/read")
    public void markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
    }


    @DeleteMapping("/clear")
    public ResponseEntity<?> clearAllNotifications(@RequestParam Long recipientId) {
        try {
            notificationService.clearNotificationsForUser(recipientId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to clear notifications: " + e.getMessage());
        }
    }


}