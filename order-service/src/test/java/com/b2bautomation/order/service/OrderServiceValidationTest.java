package com.b2bautomation.order.service;

import com.b2bautomation.order.client.NotificationServiceClient;
import com.b2bautomation.order.client.QuoteClientResponse;
import com.b2bautomation.order.client.QuoteServiceClient;
import com.b2bautomation.order.dto.ChangeOrderStatusRequest;
import com.b2bautomation.order.entity.Order;
import com.b2bautomation.order.entity.OrderStatus;
import com.b2bautomation.order.repository.OrderRepository;
import com.b2bautomation.order.repository.OrderStatusHistoryRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OrderServiceValidationTest {

    private final OrderRepository orderRepository = mock(OrderRepository.class);
    private final QuoteServiceClient quoteServiceClient = mock(QuoteServiceClient.class);
    private final OrderService orderService = new OrderService(
            orderRepository,
            mock(OrderStatusHistoryRepository.class),
            quoteServiceClient,
            mock(NotificationServiceClient.class)
    );

    @Test
    void cannotCreateOrderFromNonApprovedQuote() {
        QuoteClientResponse quote = new QuoteClientResponse();
        setField(quote, "id", 1L);
        setField(quote, "status", "SUBMITTED");

        when(orderRepository.existsByQuoteId(1L)).thenReturn(false);
        when(quoteServiceClient.getQuoteById(1L)).thenReturn(quote);

        assertThatThrownBy(() -> orderService.createOrderFromQuote(1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Order can be created only from APPROVED quote");
    }

    @Test
    void cannotMoveCompletedOrderToInProgress() {
        Order order = order(OrderStatus.COMPLETED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.markInProgress(1L, statusRequest()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Only CREATED order can be moved to IN_PROGRESS");
    }

    @Test
    void cannotCancelCompletedOrder() {
        Order order = order(OrderStatus.COMPLETED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancelOrder(1L, statusRequest()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Completed order cannot be cancelled");
    }

    private Order order(OrderStatus status) {
        Order order = new Order();
        order.setOrderNumber("O-0001");
        order.setQuoteId(1L);
        order.setCustomerCompanyName("Acme Ltd");
        order.setContactPerson("Anna Buyer");
        order.setStatus(status);
        order.setCreatedBy(10L);
        return order;
    }

    private ChangeOrderStatusRequest statusRequest() {
        ChangeOrderStatusRequest request = new ChangeOrderStatusRequest();
        request.setChangedBy(10L);
        request.setComment("status change");
        return request;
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
