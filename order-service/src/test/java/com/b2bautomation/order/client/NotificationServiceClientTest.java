package com.b2bautomation.order.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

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
    void createsNotification() {
        server.expect(requestTo("http://notification-service/api/notifications"))
                .andExpect(method(POST))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        client.createNotification(1L, "ORDER_CREATED", "Created", "Order created", "ORDER", 20L);

        server.verify();
    }

    @Test
    void createsAuditEvent() {
        server.expect(requestTo("http://notification-service/api/notifications/audit-events"))
                .andExpect(method(POST))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        client.createAuditEvent("ORDER", 20L, "CREATED", 1L, "admin", Map.of("source", "quote"));

        server.verify();
    }
}
