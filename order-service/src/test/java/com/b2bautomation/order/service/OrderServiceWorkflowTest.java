package com.b2bautomation.order.service;

import com.b2bautomation.order.client.NotificationServiceClient;
import com.b2bautomation.order.client.QuoteClientResponse;
import com.b2bautomation.order.client.QuoteItemClientResponse;
import com.b2bautomation.order.client.QuoteServiceClient;
import com.b2bautomation.order.dto.OrderResponse;
import com.b2bautomation.order.entity.Order;
import com.b2bautomation.order.entity.OrderStatus;
import com.b2bautomation.order.repository.OrderRepository;
import com.b2bautomation.order.repository.OrderStatusHistoryRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderServiceWorkflowTest {

    private final OrderRepository orderRepository = mock(OrderRepository.class);
    private final OrderStatusHistoryRepository statusHistoryRepository = mock(OrderStatusHistoryRepository.class);
    private final QuoteServiceClient quoteServiceClient = mock(QuoteServiceClient.class);
    private final NotificationServiceClient notificationServiceClient = mock(NotificationServiceClient.class);

    private final OrderService orderService = new OrderService(
            orderRepository,
            statusHistoryRepository,
            quoteServiceClient,
            notificationServiceClient
    );

    @Test
    void approvedQuoteCanBecomeOrder() {
        QuoteClientResponse quote = approvedQuote();
        when(orderRepository.existsByQuoteId(1L)).thenReturn(false);
        when(quoteServiceClient.getQuoteById(1L)).thenReturn(quote);
        when(orderRepository.count()).thenReturn(0L);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            setField(order, "id", 1L);
            return order;
        });

        OrderResponse response = orderService.createOrderFromQuote(1L);

        assertThat(response.getOrderNumber()).isEqualTo("O-0001");
        assertThat(response.getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(response.getQuoteId()).isEqualTo(1L);
        assertThat(response.getItems()).hasSize(1);
        verify(statusHistoryRepository).save(any());
        verify(notificationServiceClient).createNotification(
                10L,
                "ORDER_CREATED",
                "Order created",
                "Order O-0001 was created from quote",
                "ORDER",
                1L
        );
    }

    private QuoteClientResponse approvedQuote() {
        QuoteItemClientResponse item = new QuoteItemClientResponse();
        setField(item, "id", 1000L);
        setField(item, "productId", 100L);
        setField(item, "productNameSnapshot", "Laptop");
        setField(item, "productSkuSnapshot", "LAP-001");
        setField(item, "unitPriceSnapshot", new BigDecimal("1000.00"));
        setField(item, "quantity", 1);
        setField(item, "lineTotal", new BigDecimal("1000.00"));

        QuoteClientResponse quote = new QuoteClientResponse();
        setField(quote, "id", 1L);
        setField(quote, "quoteNumber", "Q-0001");
        setField(quote, "customerCompanyName", "Acme Ltd");
        setField(quote, "contactPerson", "Anna Buyer");
        setField(quote, "contactEmail", "anna@example.com");
        setField(quote, "status", "APPROVED");
        setField(quote, "totalAmount", new BigDecimal("1000.00"));
        setField(quote, "createdBy", 10L);
        setField(quote, "items", List.of(item));

        return quote;
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
