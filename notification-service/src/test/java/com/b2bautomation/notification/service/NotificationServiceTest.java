package com.b2bautomation.notification.service;

import com.b2bautomation.notification.dto.CreateNotificationRequest;
import com.b2bautomation.notification.entity.Notification;
import com.b2bautomation.notification.repository.AuditEventRepository;
import com.b2bautomation.notification.repository.NotificationRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificationServiceTest {

    private final NotificationRepository notificationRepository = mock(NotificationRepository.class);
    private final NotificationService notificationService = new NotificationService(
            notificationRepository,
            mock(AuditEventRepository.class)
    );

    @Test
    void createsUnreadNotification() {
        CreateNotificationRequest request = request();
        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Notification notification = notificationService.createNotification(request);

        assertThat(notification.getUserId()).isEqualTo(10L);
        assertThat(notification.getType()).isEqualTo("QUOTE_APPROVED");
        assertThat(notification.getIsRead()).isFalse();
        assertThat(notification.getCreatedAt()).isNotNull();
    }

    @Test
    void marksNotificationAsRead() {
        Notification notification = new Notification();
        notification.setIsRead(false);

        when(notificationRepository.findById("abc")).thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Notification updated = notificationService.markAsRead("abc");

        assertThat(updated.getIsRead()).isTrue();
    }

    @Test
    void deletesExistingNotification() {
        when(notificationRepository.existsById("abc")).thenReturn(true);

        notificationService.deleteNotification("abc");

        verify(notificationRepository).deleteById("abc");
    }

    @Test
    void rejectsDeletingMissingNotification() {
        when(notificationRepository.existsById("missing")).thenReturn(false);

        assertThatThrownBy(() -> notificationService.deleteNotification("missing"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Notification not found: missing");
    }

    private CreateNotificationRequest request() {
        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setUserId(10L);
        request.setType("QUOTE_APPROVED");
        request.setTitle("Quote approved");
        request.setMessage("Quote Q-0001 was approved");
        request.setEntityType("QUOTE");
        request.setEntityId(1L);
        return request;
    }
}
