package com.b2bautomation.notification.service;

import com.b2bautomation.notification.dto.CreateAuditEventRequest;
import com.b2bautomation.notification.dto.CreateNotificationRequest;
import com.b2bautomation.notification.entity.AuditEvent;
import com.b2bautomation.notification.entity.Notification;
import com.b2bautomation.notification.repository.AuditEventRepository;
import com.b2bautomation.notification.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final AuditEventRepository auditEventRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               AuditEventRepository auditEventRepository) {
        this.notificationRepository = notificationRepository;
        this.auditEventRepository = auditEventRepository;
    }

    public Notification createNotification(CreateNotificationRequest request) {
        Notification notification = new Notification();
        notification.setUserId(request.getUserId());
        notification.setType(request.getType());
        notification.setTitle(request.getTitle());
        notification.setMessage(request.getMessage());
        notification.setEntityType(request.getEntityType());
        notification.setEntityId(request.getEntityId());
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        return notificationRepository.save(notification);
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    public List<Notification> getNotificationsByUserId(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Notification markAsRead(String notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found: " + notificationId));

        notification.setIsRead(true);
        return notificationRepository.save(notification);
    }

    public void deleteNotification(String notificationId) {
        if (!notificationRepository.existsById(notificationId)) {
            throw new IllegalArgumentException("Notification not found: " + notificationId);
        }

        notificationRepository.deleteById(notificationId);
    }

    public AuditEvent createAuditEvent(CreateAuditEventRequest request) {
        AuditEvent event = new AuditEvent();
        event.setEntityType(request.getEntityType());
        event.setEntityId(request.getEntityId());
        event.setAction(request.getAction());
        event.setPerformedBy(request.getPerformedBy());
        event.setPerformedByUsername(request.getPerformedByUsername());
        event.setDetails(request.getDetails());
        event.setCreatedAt(LocalDateTime.now());

        return auditEventRepository.save(event);
    }

    public List<AuditEvent> getAuditEvents(String entityType, Long entityId) {
        return auditEventRepository.findByEntityTypeAndEntityIdOrderByCreatedAtAsc(entityType, entityId);
    }
}
