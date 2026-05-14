package com.b2bautomation.order.service;

import com.b2bautomation.order.client.NotificationServiceClient;
import com.b2bautomation.order.client.QuoteClientResponse;
import com.b2bautomation.order.client.QuoteServiceClient;
import com.b2bautomation.order.dto.ChangeOrderStatusRequest;
import com.b2bautomation.order.dto.OrderResponse;
import com.b2bautomation.order.entity.Order;
import com.b2bautomation.order.entity.OrderItem;
import com.b2bautomation.order.entity.OrderStatus;
import com.b2bautomation.order.repository.OrderRepository;
import com.b2bautomation.order.repository.OrderStatusHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderServiceStatusFlowTest {

    private final OrderRepository orderRepository = mock(OrderRepository.class);
    private final OrderStatusHistoryRepository statusHistoryRepository = mock(OrderStatusHistoryRepository.class);
    private final QuoteServiceClient quoteServiceClient = mock(QuoteServiceClient.class);
    private final NotificationServiceClient notificationServiceClient = mock(NotificationServiceClient.class);

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(
                orderRepository,
                statusHistoryRepository,
                quoteServiceClient,
                notificationServiceClient
        );
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void readsAllOrdersAndOrderById() {
        Order order = order(OrderStatus.CREATED);
        when(orderRepository.findAll()).thenReturn(List.of(order));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        List<OrderResponse> all = orderService.getAllOrders();
        OrderResponse one = orderService.getOrderById(1L);

        assertThat(all).hasSize(1);
        assertThat(one.getId()).isEqualTo(1L);
        assertThat(one.getItems()).hasSize(1);
    }

    @Test
    void movesOrderThroughInProgressCompleteAndCancel() {
        Order created = order(OrderStatus.CREATED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(created));

        OrderResponse inProgress = orderService.markInProgress(1L, request("start"));
        OrderResponse completed = orderService.completeOrder(1L, request("done"));

        Order cancellable = order(OrderStatus.IN_PROGRESS);
        when(orderRepository.findById(2L)).thenReturn(Optional.of(cancellable));
        OrderResponse cancelled = orderService.cancelOrder(2L, request("cancel"));

        assertThat(inProgress.getStatus()).isEqualTo(OrderStatus.IN_PROGRESS);
        assertThat(completed.getStatus()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(cancelled.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        verify(statusHistoryRepository, org.mockito.Mockito.times(3)).save(any());
    }

    @Test
    void rejectsDuplicateOrderMissingOrderAndAlreadyCancelledOrder() {
        when(orderRepository.existsByQuoteId(10L)).thenReturn(true);

        assertThatThrownBy(() -> orderService.createOrderFromQuote(10L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Order already exists for quote: 10");

        when(orderRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderById(404L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Order not found with id: 404");

        Order cancelled = order(OrderStatus.CANCELLED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(cancelled));

        assertThatThrownBy(() -> orderService.cancelOrder(1L, request("again")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Order is already cancelled");
    }

    private Order order(OrderStatus status) {
        Order order = new Order();
        setField(order, "id", status == OrderStatus.IN_PROGRESS ? 2L : 1L);
        order.setOrderNumber("O-0001");
        order.setQuoteId(10L);
        order.setCustomerCompanyName("Acme Ltd");
        order.setContactPerson("Anna Buyer");
        order.setContactEmail("anna@example.com");
        order.setStatus(status);
        order.setTotalAmount(new BigDecimal("100.00"));
        order.setCreatedBy(10L);

        OrderItem item = new OrderItem();
        setField(item, "id", 100L);
        item.setProductId(200L);
        item.setProductNameSnapshot("CRM");
        item.setProductSkuSnapshot("CRM-BASE");
        item.setUnitPriceSnapshot(new BigDecimal("100.00"));
        item.setQuantity(1);
        item.setLineTotal(new BigDecimal("100.00"));
        order.addItem(item);
        return order;
    }

    private ChangeOrderStatusRequest request(String comment) {
        ChangeOrderStatusRequest request = new ChangeOrderStatusRequest();
        request.setChangedBy(10L);
        request.setComment(comment);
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
