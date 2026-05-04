package com.b2bautomation.quote.dto;

import com.b2bautomation.quote.entity.QuoteStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class QuoteResponse {

    private Long id;
    private String quoteNumber;
    private String customerCompanyName;
    private String contactPerson;
    private String contactEmail;
    private String contactPhone;
    private String address;
    private String comment;
    private QuoteStatus status;
    private BigDecimal subtotalAmount;
    private String discountType;
    private BigDecimal discountValue;
    private BigDecimal totalAmount;
    private LocalDate validUntil;
    private Long createdBy;
    private String approverComment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<QuoteItemResponse> items;

    public QuoteResponse(Long id,
                         String quoteNumber,
                         String customerCompanyName,
                         String contactPerson,
                         String contactEmail,
                         String contactPhone,
                         String address,
                         String comment,
                         QuoteStatus status,
                         BigDecimal subtotalAmount,
                         String discountType,
                         BigDecimal discountValue,
                         BigDecimal totalAmount,
                         LocalDate validUntil,
                         Long createdBy,
                         String approverComment,
                         LocalDateTime createdAt,
                         LocalDateTime updatedAt,
                         List<QuoteItemResponse> items) {
        this.id = id;
        this.quoteNumber = quoteNumber;
        this.customerCompanyName = customerCompanyName;
        this.contactPerson = contactPerson;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.address = address;
        this.comment = comment;
        this.status = status;
        this.subtotalAmount = subtotalAmount;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.totalAmount = totalAmount;
        this.validUntil = validUntil;
        this.createdBy = createdBy;
        this.approverComment = approverComment;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.items = items;
    }

    public Long getId() {
        return id;
    }

    public String getQuoteNumber() {
        return quoteNumber;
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

    public QuoteStatus getStatus() {
        return status;
    }

    public BigDecimal getSubtotalAmount() {
        return subtotalAmount;
    }

    public String getDiscountType() {
        return discountType;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public String getApproverComment() {
        return approverComment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<QuoteItemResponse> getItems() {
        return items;
    }
}