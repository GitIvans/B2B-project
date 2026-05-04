package com.b2bautomation.quote.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CreateQuoteRequest {

    @NotBlank
    @Size(max = 150)
    private String customerCompanyName;

    @NotBlank
    @Size(max = 100)
    private String contactPerson;

    @Size(max = 100)
    private String contactEmail;

    @Size(max = 30)
    private String contactPhone;

    @Size(max = 255)
    private String address;

    @Size(max = 500)
    private String comment;

    private LocalDate validUntil;

    @NotNull
    private Long createdBy;

    private String discountType = "NONE";

    private BigDecimal discountValue = BigDecimal.ZERO;

    @Valid
    private List<CreateQuoteItemRequest> items = new ArrayList<>();

    public CreateQuoteRequest() {
    }

    public String getCustomerCompanyName() {
        return customerCompanyName;
    }

    public void setCustomerCompanyName(String customerCompanyName) {
        this.customerCompanyName = customerCompanyName;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    public void setValidUntil(LocalDate validUntil) {
        this.validUntil = validUntil;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public String getDiscountType() {
        return discountType;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(BigDecimal discountValue) {
        this.discountValue = discountValue;
    }

    public List<CreateQuoteItemRequest> getItems() {
        return items;
    }

    public void setItems(List<CreateQuoteItemRequest> items) {
        this.items = items;
    }
}