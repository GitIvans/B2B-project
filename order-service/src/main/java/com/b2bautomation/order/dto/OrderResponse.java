package com.b2bautomation.order.dto;

import com.b2bautomation.order.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderResponse {

    private Long id;
    private String orderNumber;
    private Long quoteId;
    private String customerCompanyName;
    private String contactPerson;
    private String contactEmail;
    private String contactPhone;
    private String address;
    private String comment;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<OrderItemResponse> items;

    public OrderResponse(Long id, String orderNumber, Long quoteId, String customerCompanyName,
                         String contactPerson, String contactEmail, String contactPhone,
                         String address, String comment, OrderStatus status, BigDecimal totalAmount,
                         Long createdBy, LocalDateTime createdAt, LocalDateTime updatedAt,
                         List<OrderItemResponse> items) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.quoteId = quoteId;
        this.customerCompanyName = customerCompanyName;
        this.contactPerson = contactPerson;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.address = address;
        this.comment = comment;
        this.status = status;
        this.totalAmount = totalAmount;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.items = items;
    }

    public Long getId() {
        return id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public Long getQuoteId() {
        return quoteId;
    }

    public String getCustomerCompanyName() {
        return customerCompanyName;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public String getAddress() {
        return address;
    }

    public String getComment() {
        return comment;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<OrderItemResponse> getItems() {
        return items;
    }
}