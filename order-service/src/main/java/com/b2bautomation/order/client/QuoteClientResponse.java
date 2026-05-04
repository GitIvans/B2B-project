package com.b2bautomation.order.client;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class QuoteClientResponse {

    private Long id;
    private String quoteNumber;
    private String customerCompanyName;
    private String contactPerson;
    private String contactEmail;
    private String contactPhone;
    private String address;
    private String comment;
    private String status;
    private BigDecimal totalAmount;
    private LocalDate validUntil;
    private Long createdBy;
    private String approverComment;
    private List<QuoteItemClientResponse> items;

    public QuoteClientResponse() {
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

    public String getStatus() {
        return status;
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

    public List<QuoteItemClientResponse> getItems() {
        return items;
    }
}