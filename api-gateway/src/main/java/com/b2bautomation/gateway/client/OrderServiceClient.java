package com.b2bautomation.gateway.client;

import com.b2bautomation.gateway.dto.ChangeOrderStatusForm;
import com.b2bautomation.gateway.dto.OrderViewDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
public class OrderServiceClient {

    private final RestTemplate restTemplate;
    private final String orderServiceBaseUrl;

    public OrderServiceClient(RestTemplate restTemplate,
                              @Value("${order-service.base-url}") String orderServiceBaseUrl) {
        this.restTemplate = restTemplate;
        this.orderServiceBaseUrl = orderServiceBaseUrl;
    }

    public List<OrderViewDto> getAllOrders() {
        return restTemplate.exchange(
                orderServiceBaseUrl + "/api/orders",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<OrderViewDto>>() {}
        ).getBody();
    }

    public OrderViewDto getOrderById(Long id) {
        return restTemplate.getForObject(
                orderServiceBaseUrl + "/api/orders/" + id,
                OrderViewDto.class
        );
    }

    public OrderViewDto createOrderFromQuote(Long quoteId) {
        return restTemplate.postForObject(
                orderServiceBaseUrl + "/api/orders/from-quote/" + quoteId,
                null,
                OrderViewDto.class
        );
    }

    public OrderViewDto markInProgress(Long orderId, ChangeOrderStatusForm form) {
        HttpEntity<ChangeOrderStatusForm> request = new HttpEntity<>(form);

        return restTemplate.postForObject(
                orderServiceBaseUrl + "/api/orders/" + orderId + "/in-progress",
                request,
                OrderViewDto.class
        );
    }

    public OrderViewDto completeOrder(Long orderId, ChangeOrderStatusForm form) {
        HttpEntity<ChangeOrderStatusForm> request = new HttpEntity<>(form);

        return restTemplate.postForObject(
                orderServiceBaseUrl + "/api/orders/" + orderId + "/complete",
                request,
                OrderViewDto.class
        );
    }

    public OrderViewDto cancelOrder(Long orderId, ChangeOrderStatusForm form) {
        HttpEntity<ChangeOrderStatusForm> request = new HttpEntity<>(form);

        return restTemplate.postForObject(
                orderServiceBaseUrl + "/api/orders/" + orderId + "/cancel",
                request,
                OrderViewDto.class
        );
    }
}