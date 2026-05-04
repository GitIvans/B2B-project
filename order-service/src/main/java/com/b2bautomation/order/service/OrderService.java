package com.b2bautomation.order.service;

import com.b2bautomation.order.client.NotificationServiceClient;
import com.b2bautomation.order.client.QuoteClientResponse;
import com.b2bautomation.order.client.QuoteItemClientResponse;
import com.b2bautomation.order.client.QuoteServiceClient;
import com.b2bautomation.order.dto.ChangeOrderStatusRequest;
import com.b2bautomation.order.dto.OrderItemResponse;
import com.b2bautomation.order.dto.OrderResponse;
import com.b2bautomation.order.entity.Order;
import com.b2bautomation.order.entity.OrderItem;
import com.b2bautomation.order.entity.OrderStatus;
import com.b2bautomation.order.entity.OrderStatusHistory;
import com.b2bautomation.order.repository.OrderRepository;
import com.b2bautomation.order.repository.OrderStatusHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final QuoteServiceClient quoteServiceClient;
    private final NotificationServiceClient notificationServiceClient;

    public OrderService(OrderRepository orderRepository,
                        OrderStatusHistoryRepository orderStatusHistoryRepository,
                        QuoteServiceClient quoteServiceClient,
                        NotificationServiceClient notificationServiceClient) {
        this.orderRepository = orderRepository;
        this.orderStatusHistoryRepository = orderStatusHistoryRepository;
        this.quoteServiceClient = quoteServiceClient;
        this.notificationServiceClient = notificationServiceClient;
    }

    @Transactional
    public OrderResponse createOrderFromQuote(Long quoteId) {
        if (orderRepository.existsByQuoteId(quoteId)) {
            throw new IllegalArgumentException("Order already exists for quote: " + quoteId);
        }

        QuoteClientResponse quote = quoteServiceClient.getQuoteById(quoteId);

        if (!"APPROVED".equalsIgnoreCase(quote.getStatus())) {
            throw new IllegalArgumentException("Order can be created only from APPROVED quote");
        }

        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setQuoteId(quote.getId());
        order.setCustomerCompanyName(quote.getCustomerCompanyName());
        order.setContactPerson(quote.getContactPerson());
        order.setContactEmail(quote.getContactEmail());
        order.setContactPhone(quote.getContactPhone());
        order.setAddress(quote.getAddress());
        order.setComment(quote.getComment());
        order.setStatus(OrderStatus.CREATED);
        order.setTotalAmount(quote.getTotalAmount());
        order.setCreatedBy(quote.getCreatedBy());

        for (QuoteItemClientResponse quoteItem : quote.getItems()) {
            OrderItem item = new OrderItem();
            item.setProductId(quoteItem.getProductId());
            item.setProductNameSnapshot(quoteItem.getProductNameSnapshot());
            item.setProductSkuSnapshot(quoteItem.getProductSkuSnapshot());
            item.setUnitPriceSnapshot(quoteItem.getUnitPriceSnapshot());
            item.setQuantity(quoteItem.getQuantity());
            item.setLineTotal(quoteItem.getLineTotal());
            order.addItem(item);
        }

        Order savedOrder = orderRepository.save(order);

        saveStatusHistory(
                savedOrder.getId(),
                null,
                OrderStatus.CREATED,
                savedOrder.getCreatedBy(),
                "Order created from approved quote"
        );

        notificationServiceClient.createNotification(
                savedOrder.getCreatedBy(),
                "ORDER_CREATED",
                "Order created",
                "Order " + savedOrder.getOrderNumber() + " was created from quote",
                "ORDER",
                savedOrder.getId()
        );

        notificationServiceClient.createAuditEvent(
                "ORDER",
                savedOrder.getId(),
                "ORDER_CREATED",
                savedOrder.getCreatedBy(),
                "system",
                Map.of(
                        "orderNumber", savedOrder.getOrderNumber(),
                        "quoteId", savedOrder.getQuoteId(),
                        "status", savedOrder.getStatus().name()
                )
        );

        return mapToResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + id));
        return mapToResponse(order);
    }

    @Transactional
    public OrderResponse markInProgress(Long orderId, ChangeOrderStatusRequest request) {
        Order order = getOrderEntity(orderId);

        if (order.getStatus() != OrderStatus.CREATED) {
            throw new IllegalArgumentException("Only CREATED order can be moved to IN_PROGRESS");
        }

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(OrderStatus.IN_PROGRESS);

        Order savedOrder = orderRepository.save(order);
        saveStatusHistory(savedOrder.getId(), oldStatus, OrderStatus.IN_PROGRESS, request.getChangedBy(), request.getComment());

        notificationServiceClient.createNotification(
                request.getChangedBy(),
                "ORDER_STATUS_CHANGED",
                "Order in progress",
                "Order " + savedOrder.getOrderNumber() + " is now IN_PROGRESS",
                "ORDER",
                savedOrder.getId()
        );

        notificationServiceClient.createAuditEvent(
                "ORDER",
                savedOrder.getId(),
                "ORDER_IN_PROGRESS",
                request.getChangedBy(),
                "system",
                Map.of(
                        "oldStatus", oldStatus.name(),
                        "newStatus", OrderStatus.IN_PROGRESS.name(),
                        "orderNumber", savedOrder.getOrderNumber(),
                        "comment", request.getComment()
                )
        );

        return mapToResponse(savedOrder);
    }

    @Transactional
    public OrderResponse completeOrder(Long orderId, ChangeOrderStatusRequest request) {
        Order order = getOrderEntity(orderId);

        if (order.getStatus() != OrderStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("Only IN_PROGRESS order can be completed");
        }

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(OrderStatus.COMPLETED);

        Order savedOrder = orderRepository.save(order);
        saveStatusHistory(savedOrder.getId(), oldStatus, OrderStatus.COMPLETED, request.getChangedBy(), request.getComment());

        notificationServiceClient.createNotification(
                request.getChangedBy(),
                "ORDER_STATUS_CHANGED",
                "Order completed",
                "Order " + savedOrder.getOrderNumber() + " was completed",
                "ORDER",
                savedOrder.getId()
        );

        notificationServiceClient.createAuditEvent(
                "ORDER",
                savedOrder.getId(),
                "ORDER_COMPLETED",
                request.getChangedBy(),
                "system",
                Map.of(
                        "oldStatus", oldStatus.name(),
                        "newStatus", OrderStatus.COMPLETED.name(),
                        "orderNumber", savedOrder.getOrderNumber(),
                        "comment", request.getComment()
                )
        );

        return mapToResponse(savedOrder);
    }

    @Transactional
    public OrderResponse cancelOrder(Long orderId, ChangeOrderStatusRequest request) {
        Order order = getOrderEntity(orderId);

        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new IllegalArgumentException("Completed order cannot be cancelled");
        }

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException("Order is already cancelled");
        }

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(OrderStatus.CANCELLED);

        Order savedOrder = orderRepository.save(order);
        saveStatusHistory(savedOrder.getId(), oldStatus, OrderStatus.CANCELLED, request.getChangedBy(), request.getComment());

        notificationServiceClient.createNotification(
                request.getChangedBy(),
                "ORDER_STATUS_CHANGED",
                "Order cancelled",
                "Order " + savedOrder.getOrderNumber() + " was cancelled",
                "ORDER",
                savedOrder.getId()
        );

        notificationServiceClient.createAuditEvent(
                "ORDER",
                savedOrder.getId(),
                "ORDER_CANCELLED",
                request.getChangedBy(),
                "system",
                Map.of(
                        "oldStatus", oldStatus.name(),
                        "newStatus", OrderStatus.CANCELLED.name(),
                        "orderNumber", savedOrder.getOrderNumber(),
                        "comment", request.getComment()
                )
        );

        return mapToResponse(savedOrder);
    }

    private Order getOrderEntity(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + orderId));
    }

    private void saveStatusHistory(Long orderId,
                                   OrderStatus oldStatus,
                                   OrderStatus newStatus,
                                   Long changedBy,
                                   String comment) {
        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrderId(orderId);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(changedBy);
        history.setComment(comment);
        orderStatusHistoryRepository.save(history);
    }

    private String generateOrderNumber() {
        long count = orderRepository.count() + 1;
        return String.format("O-%04d", count);
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getProductId(),
                        item.getProductNameSnapshot(),
                        item.getProductSkuSnapshot(),
                        item.getUnitPriceSnapshot(),
                        item.getQuantity(),
                        item.getLineTotal()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getQuoteId(),
                order.getCustomerCompanyName(),
                order.getContactPerson(),
                order.getContactEmail(),
                order.getContactPhone(),
                order.getAddress(),
                order.getComment(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCreatedBy(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                items
        );
    }
}