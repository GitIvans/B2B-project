package com.b2bautomation.gateway.dto;

import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

public class UpdateQuoteDiscountForm {

    private String discountType = "NONE";

    @DecimalMin(value = "0.00")
    private BigDecimal discountValue = BigDecimal.ZERO;

    public UpdateQuoteDiscountForm() {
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
}