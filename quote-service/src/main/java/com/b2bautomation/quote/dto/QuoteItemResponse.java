package com.b2bautomation.quote.dto;

import java.math.BigDecimal;

public class QuoteItemResponse {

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

    public QuoteItemResponse(Long id,
                             Long productId,
                             String productNameSnapshot,
                             String productSkuSnapshot,
                             BigDecimal unitPriceSnapshot,
                             Integer quantity,
                             String discountType,
                             BigDecimal discountValue,
                             BigDecimal lineTotalBeforeDiscount,
                             BigDecimal lineTotal) {
        this.id = id;
        this.productId = productId;
        this.productNameSnapshot = productNameSnapshot;
        this.productSkuSnapshot = productSkuSnapshot;
        this.unitPriceSnapshot = unitPriceSnapshot;
        this.quantity = quantity;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.lineTotalBeforeDiscount = lineTotalBeforeDiscount;
        this.lineTotal = lineTotal;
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
}