package com.b2bautomation.gateway.client;

import com.b2bautomation.gateway.dto.ChangeOrderStatusForm;
import com.b2bautomation.gateway.dto.OrderViewDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class OrderServiceClientTest {

    private MockRestServiceServer server;
    private OrderServiceClient client;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        server = MockRestServiceServer.createServer(restTemplate);
        client = new OrderServiceClient(restTemplate, "http://order-service");
    }

    @Test
    void getsAllOrders() {
        server.expect(requestTo("http://order-service/api/orders"))
                .andExpect(method(GET))
                .andRespond(withSuccess("[{\"id\":1,\"orderNumber\":\"ORD-00001\"}]", MediaType.APPLICATION_JSON));

        List<OrderViewDto> orders = client.getAllOrders();

        assertThat(orders).hasSize(1);
        assertThat(orders.get(0).getOrderNumber()).isEqualTo("ORD-00001");
        server.verify();
    }

    @Test
    void getsOrderById() {
        server.expect(requestTo("http://order-service/api/orders/1"))
                .andExpect(method(GET))
                .andRespond(withSuccess("{\"id\":1,\"status\":\"CREATED\"}", MediaType.APPLICATION_JSON));

        OrderViewDto order = client.getOrderById(1L);

        assertThat(order.getId()).isEqualTo(1L);
        assertThat(order.getStatus()).isEqualTo("CREATED");
        server.verify();
    }

    @Test
    void createsOrderFromQuote() {
        server.expect(requestTo("http://order-service/api/orders/from-quote/10"))
                .andExpect(method(POST))
                .andRespond(withSuccess("{\"id\":2,\"quoteId\":10,\"status\":\"CREATED\"}", MediaType.APPLICATION_JSON));

        OrderViewDto order = client.createOrderFromQuote(10L);

        assertThat(order.getQuoteId()).isEqualTo(10L);
        assertThat(order.getStatus()).isEqualTo("CREATED");
        server.verify();
    }

    @Test
    void marksOrderInProgress() {
        server.expect(requestTo("http://order-service/api/orders/2/in-progress"))
                .andExpect(method(POST))
                .andRespond(withSuccess("{\"id\":2,\"status\":\"IN_PROGRESS\"}", MediaType.APPLICATION_JSON));

        OrderViewDto order = client.markInProgress(2L, statusForm());

        assertThat(order.getStatus()).isEqualTo("IN_PROGRESS");
        server.verify();
    }

    @Test
    void completesOrder() {
        server.expect(requestTo("http://order-service/api/orders/2/complete"))
                .andExpect(method(POST))
                .andRespond(withSuccess("{\"id\":2,\"status\":\"COMPLETED\"}", MediaType.APPLICATION_JSON));

        OrderViewDto order = client.completeOrder(2L, statusForm());

        assertThat(order.getStatus()).isEqualTo("COMPLETED");
        server.verify();
    }

    @Test
    void cancelsOrder() {
        server.expect(requestTo("http://order-service/api/orders/2/cancel"))
                .andExpect(method(POST))
                .andRespond(withSuccess("{\"id\":2,\"status\":\"CANCELLED\"}", MediaType.APPLICATION_JSON));

        OrderViewDto order = client.cancelOrder(2L, statusForm());

        assertThat(order.getStatus()).isEqualTo("CANCELLED");
        server.verify();
    }

    private ChangeOrderStatusForm statusForm() {
        ChangeOrderStatusForm form = new ChangeOrderStatusForm();
        form.setChangedBy(1L);
        form.setComment("ok");
        return form;
    }
}
