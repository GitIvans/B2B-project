package com.b2bautomation.notification.controller;

import com.b2bautomation.notification.dto.CreateAuditEventRequest;
import com.b2bautomation.notification.dto.CreateNotificationRequest;
import com.b2bautomation.notification.entity.AuditEvent;
import com.b2bautomation.notification.entity.Notification;
import com.b2bautomation.notification.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Notification createNotification(@Valid @RequestBody CreateNotificationRequest request) {
        return notificationService.createNotification(request);
    }

    @GetMapping
    public List<Notification> getAllNotifications(
            @RequestParam(name = "userId", required = false) Long userId
    ) {
        if (userId != null) {
            return notificationService.getNotificationsByUserId(userId);
        }
        return notificationService.getAllNotifications();
    }

    @PostMapping("/{id}/read")
    public Notification markAsRead(@PathVariable("id") String id) {
        return notificationService.markAsRead(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNotification(@PathVariable("id") String id) {
        notificationService.deleteNotification(id);
    }

    @PostMapping("/audit-events")
    @ResponseStatus(HttpStatus.CREATED)
    public AuditEvent createAuditEvent(@Valid @RequestBody CreateAuditEventRequest request) {
        return notificationService.createAuditEvent(request);
    }

    @GetMapping("/audit-events")
    public List<AuditEvent> getAuditEvents(
            @RequestParam(name = "entityType") String entityType,
            @RequestParam(name = "entityId") Long entityId
    ) {
        return notificationService.getAuditEvents(entityType, entityId);
    }
}
