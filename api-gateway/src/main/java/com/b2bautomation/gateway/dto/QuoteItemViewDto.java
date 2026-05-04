package com.b2bautomation.gateway.dto;

import java.math.BigDecimal;

public class QuoteItemViewDto {

    private Long id;
    private Long productId;
    private String productNameSnapshot;
    private String productSkuSnapshot;
    private BigDecimal unitPriceSnapshot;
    private Integer quantity;
    private String discountType;
    private BigDecimal discountValue;
    private BigDecimal lineTotalBeforeDiscount;
    private BigDecimal lineTotal;

    public QuoteItemViewDto() {
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductNameSnapshot() {
        return productNameSnapshot;
    }

    public String getProductSkuSnapshot() {
        return productSkuSnapshot;
    }

    public BigDecimal getUnitPriceSnapshot() {
        return unitPriceSnapshot;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public String getDiscountType() {
        return discountType;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public BigDecimal getLineTotalBeforeDiscount() {
        return lineTotalBeforeDiscount;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public void setProductNameSnapshot(String productNameSnapshot) {
        this.productNameSnapshot = productNameSnapshot;
    }

    public void setProductSkuSnapshot(String productSkuSnapshot) {
        this.productSkuSnapshot = productSkuSnapshot;
    }

    public void setUnitPriceSnapshot(BigDecimal unitPriceSnapshot) {
        this.unitPriceSnapshot = unitPriceSnapshot;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    public void setDiscountValue(BigDecimal discountValue) {
        this.discountValue = discountValue;
    }

    public void setLineTotalBeforeDiscount(BigDecimal lineTotalBeforeDiscount) {
        this.lineTotalBeforeDiscount = lineTotalBeforeDiscount;
    }

    public void setLineTotal(BigDecimal lineTotal) {
        this.lineTotal = lineTotal;
    }
}