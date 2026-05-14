package com.b2bautomation.order.controller;

import com.b2bautomation.order.dto.ChangeOrderStatusRequest;
import com.b2bautomation.order.dto.OrderResponse;
import com.b2bautomation.order.entity.OrderStatus;
import com.b2bautomation.order.service.OrderService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderControllerTest {

    private final OrderService orderService = mock(OrderService.class);
    private final OrderController controller = new OrderController(orderService);

    @Test
    void createsOrderFromQuote() {
        when(orderService.createOrderFromQuote(10L)).thenReturn(order(1L, OrderStatus.CREATED));

        OrderResponse result = controller.createOrderFromQuote(10L);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.CREATED);
        verify(orderService).createOrderFromQuote(10L);
    }

    @Test
    void getsAllOrders() {
        when(orderService.getAllOrders()).thenReturn(List.of(order(1L, OrderStatus.CREATED)));

        List<OrderResponse> result = controller.getAllOrders();

        assertThat(result).hasSize(1);
        verify(orderService).getAllOrders();
    }

    @Test
    void getsOrderById() {
        when(orderService.getOrderById(1L)).thenReturn(order(1L, OrderStatus.CREATED));

        OrderResponse result = controller.getOrderById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        verify(orderService).getOrderById(1L);
    }

    @Test
    void changesOrderStatuses() {
        ChangeOrderStatusRequest request = new ChangeOrderStatusRequest();
        when(orderService.markInProgress(1L, request)).thenReturn(order(1L, OrderStatus.IN_PROGRESS));
        when(orderService.completeOrder(1L, request)).thenReturn(order(1L, OrderStatus.COMPLETED));
        when(orderService.cancelOrder(1L, request)).thenReturn(order(1L, OrderStatus.CANCELLED));

        assertThat(controller.markInProgress(1L, request).getStatus()).isEqualTo(OrderStatus.IN_PROGRESS);
        assertThat(controller.completeOrder(1L, request).getStatus()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(controller.cancelOrder(1L, request).getStatus()).isEqualTo(OrderStatus.CANCELLED);
        verify(orderService).markInProgress(1L, request);
        verify(orderService).completeOrder(1L, request);
        verify(orderService).cancelOrder(1L, request);
    }

    private OrderResponse order(Long id, OrderStatus status) {
        return new OrderResponse(id, "ORD-00001", 10L, "Acme", "John", "john@example.com", null, null, null, status, BigDecimal.TEN, 1L, null, null, List.of());
    }
}
