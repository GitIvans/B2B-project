package com.b2bautomation.gateway.client;

import com.b2bautomation.gateway.dto.AuditEventViewDto;
import com.b2bautomation.gateway.dto.NotificationViewDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
public class NotificationServiceClient {

    private final RestTemplate restTemplate;
    private final String notificationServiceBaseUrl;

    public NotificationServiceClient(RestTemplate restTemplate,
                                     @Value("${notification-service.base-url}") String notificationServiceBaseUrl) {
        this.restTemplate = restTemplate;
        this.notificationServiceBaseUrl = notificationServiceBaseUrl;
    }

    public List<NotificationViewDto> getAllNotifications() {
        return restTemplate.exchange(
                notificationServiceBaseUrl + "/api/notifications",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<NotificationViewDto>>() {}
        ).getBody();
    }

    public List<NotificationViewDto> getNotificationsByUserId(Long userId) {
        return restTemplate.exchange(
                notificationServiceBaseUrl + "/api/notifications?userId=" + userId,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<NotificationViewDto>>() {}
        ).getBody();
    }

    public void markAsRead(String id) {
        restTemplate.postForObject(
                notificationServiceBaseUrl + "/api/notifications/" + id + "/read",
                null,
                Object.class
        );
    }

    public void deleteNotification(String id) {
        restTemplate.exchange(
                notificationServiceBaseUrl + "/api/notifications/" + id,
                HttpMethod.DELETE,
                null,
                Void.class
        );
    }

    public List<AuditEventViewDto> getAuditEvents(String entityType, Long entityId) {
        return restTemplate.exchange(
                notificationServiceBaseUrl + "/api/notifications/audit-events?entityType=" + entityType + "&entityId=" + entityId,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<AuditEventViewDto>>() {}
        ).getBody();
    }
}
