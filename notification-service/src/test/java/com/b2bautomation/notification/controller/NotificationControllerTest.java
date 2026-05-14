package com.b2bautomation.notification.controller;

import com.b2bautomation.notification.dto.CreateAuditEventRequest;
import com.b2bautomation.notification.dto.CreateNotificationRequest;
import com.b2bautomation.notification.entity.AuditEvent;
import com.b2bautomation.notification.entity.Notification;
import com.b2bautomation.notification.service.NotificationService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificationControllerTest {

    private final NotificationService notificationService = mock(NotificationService.class);
    private final NotificationController controller = new NotificationController(notificationService);

    @Test
    void createsNotification() {
        CreateNotificationRequest request = new CreateNotificationRequest();
        Notification notification = notification(1L);
        when(notificationService.createNotification(request)).thenReturn(notification);

        Notification result = controller.createNotification(request);

        assertThat(result).isSameAs(notification);
        verify(notificationService).createNotification(request);
    }

    @Test
    void getsAllNotificationsWhenUserIdIsNotProvided() {
        when(notificationService.getAllNotifications()).thenReturn(List.of(notification(1L)));

        List<Notification> result = controller.getAllNotifications(null);

        assertThat(result).hasSize(1);
        verify(notificationService).getAllNotifications();
    }

    @Test
    void getsNotificationsByUserIdWhenUserIdIsProvided() {
        when(notificationService.getNotificationsByUserId(2L)).thenReturn(List.of(notification(2L)));

        List<Notification> result = controller.getAllNotifications(2L);

        assertThat(result).hasSize(1);
        verify(notificationService).getNotificationsByUserId(2L);
    }

    @Test
    void marksNotificationAsRead() {
        Notification notification = notification(1L);
        notification.setIsRead(true);
        when(notificationService.markAsRead("n1")).thenReturn(notification);

        Notification result = controller.markAsRead("n1");

        assertThat(result.getIsRead()).isTrue();
        verify(notificationService).markAsRead("n1");
    }

    @Test
    void deletesNotification() {
        controller.deleteNotification("n1");

        verify(notificationService).deleteNotification("n1");
    }

    @Test
    void createsAuditEvent() {
        CreateAuditEventRequest request = new CreateAuditEventRequest();
        AuditEvent event = auditEvent();
        when(notificationService.createAuditEvent(request)).thenReturn(event);

        AuditEvent result = controller.createAuditEvent(request);

        assertThat(result).isSameAs(event);
        verify(notificationService).createAuditEvent(request);
    }

    @Test
    void getsAuditEvents() {
        when(notificationService.getAuditEvents("QUOTE", 10L)).thenReturn(List.of(auditEvent()));

        List<AuditEvent> result = controller.getAuditEvents("QUOTE", 10L);

        assertThat(result).hasSize(1);
        verify(notificationService).getAuditEvents("QUOTE", 10L);
    }

    private Notification notification(Long userId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle("Title");
        return notification;
    }

    private AuditEvent auditEvent() {
        AuditEvent event = new AuditEvent();
        event.setEntityType("QUOTE");
        event.setEntityId(10L);
        event.setAction("APPROVED");
        return event;
    }
}
