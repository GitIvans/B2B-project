package com.b2bautomation.order.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class NotificationServiceClient {

    private final RestTemplate restTemplate;
    private final String notificationServiceBaseUrl;

    public NotificationServiceClient(RestTemplate restTemplate,
                                     @Value("${notification-service.base-url}") String notificationServiceBaseUrl) {
        this.restTemplate = restTemplate;
        this.notificationServiceBaseUrl = notificationServiceBaseUrl;
    }

    public void createNotification(Long userId,
                                   String type,
                                   String title,
                                   String message,
                                   String entityType,
                                   Long entityId) {
        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setUserId(userId);
        request.setType(type);
        request.setTitle(title);
        request.setMessage(message);
        request.setEntityType(entityType);
        request.setEntityId(entityId);

        restTemplate.postForObject(
                notificationServiceBaseUrl + "/api/notifications",
                request,
                Object.class
        );
    }

    public void createAuditEvent(String entityType,
                                 Long entityId,
                                 String action,
                                 Long performedBy,
                                 String performedByUsername,
                                 Map<String, Object> details) {
        CreateAuditEventRequest request = new CreateAuditEventRequest();
        request.setEntityType(entityType);
        request.setEntityId(entityId);
        request.setAction(action);
        request.setPerformedBy(performedBy);
        request.setPerformedByUsername(performedByUsername);
        request.setDetails(details);

        restTemplate.postForObject(
                notificationServiceBaseUrl + "/api/notifications/audit-events",
                request,
                Object.class
        );
    }
}