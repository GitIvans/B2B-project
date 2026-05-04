package com.b2bautomation.quote.dto;

import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

public class UpdateQuoteDiscountRequest {

    private String discountType = "NONE";

    @DecimalMin(value = "0.00")
    private BigDecimal discountValue = BigDecimal.ZERO;

    public UpdateQuoteDiscountRequest() {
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