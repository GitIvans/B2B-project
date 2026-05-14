package com.b2bautomation.gateway.client;

import com.b2bautomation.gateway.dto.AuditEventViewDto;
import com.b2bautomation.gateway.dto.NotificationViewDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class NotificationServiceClientTest {

    private MockRestServiceServer server;
    private NotificationServiceClient client;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        server = MockRestServiceServer.createServer(restTemplate);
        client = new NotificationServiceClient(restTemplate, "http://notification-service");
    }

    @Test
    void getsAllNotifications() {
        server.expect(requestTo("http://notification-service/api/notifications"))
                .andExpect(method(GET))
                .andRespond(withSuccess("[{\"id\":\"n1\",\"userId\":1,\"title\":\"Quote approved\"}]", MediaType.APPLICATION_JSON));

        List<NotificationViewDto> notifications = client.getAllNotifications();

        assertThat(notifications).hasSize(1);
        assertThat(notifications.get(0).getTitle()).isEqualTo("Quote approved");
        server.verify();
    }

    @Test
    void getsNotificationsByUserId() {
        server.expect(requestTo("http://notification-service/api/notifications?userId=2"))
                .andExpect(method(GET))
                .andRespond(withSuccess("[{\"id\":\"n2\",\"userId\":2,\"title\":\"Approval needed\"}]", MediaType.APPLICATION_JSON));

        List<NotificationViewDto> notifications = client.getNotificationsByUserId(2L);

        assertThat(notifications).hasSize(1);
        assertThat(notifications.get(0).getUserId()).isEqualTo(2L);
        server.verify();
    }

    @Test
    void marksNotificationAsRead() {
        server.expect(requestTo("http://notification-service/api/notifications/n1/read"))
                .andExpect(method(POST))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        client.markAsRead("n1");

        server.verify();
    }

    @Test
    void deletesNotification() {
        server.expect(requestTo("http://notification-service/api/notifications/n1"))
                .andExpect(method(DELETE))
                .andRespond(withSuccess());

        client.deleteNotification("n1");

        server.verify();
    }

    @Test
    void getsAuditEvents() {
        server.expect(requestTo("http://notification-service/api/notifications/audit-events?entityType=QUOTE&entityId=10"))
                .andExpect(method(GET))
                .andRespond(withSuccess("[{\"id\":\"a1\",\"entityType\":\"QUOTE\",\"entityId\":10,\"action\":\"APPROVED\"}]", MediaType.APPLICATION_JSON));

        List<AuditEventViewDto> events = client.getAuditEvents("QUOTE", 10L);

        assertThat(events).hasSize(1);
        assertThat(events.get(0).getAction()).isEqualTo("APPROVED");
        server.verify();
    }
}
