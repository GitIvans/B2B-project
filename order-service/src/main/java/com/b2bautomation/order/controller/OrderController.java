package com.b2bautomation.order.controller;

import com.b2bautomation.order.dto.ChangeOrderStatusRequest;
import com.b2bautomation.order.dto.OrderResponse;
import com.b2bautomation.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/from-quote/{quoteId}")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrderFromQuote(@PathVariable("quoteId") Long quoteId) {
        return orderService.createOrderFromQuote(quoteId);
    }

    @GetMapping
    public List<OrderResponse> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public OrderResponse getOrderById(@PathVariable("id") Long id) {
        return orderService.getOrderById(id);
    }

    @PostMapping("/{id}/in-progress")
    public OrderResponse markInProgress(
            @PathVariable("id") Long id,
            @Valid @RequestBody ChangeOrderStatusRequest request
    ) {
        return orderService.markInProgress(id, request);
    }

    @PostMapping("/{id}/complete")
    public OrderResponse completeOrder(
            @PathVariable("id") Long id,
            @Valid @RequestBody ChangeOrderStatusRequest request
    ) {
        return orderService.completeOrder(id, request);
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancelOrder(
            @PathVariable("id") Long id,
            @Valid @RequestBody ChangeOrderStatusRequest request
    ) {
        return orderService.cancelOrder(id, request);
    }
}