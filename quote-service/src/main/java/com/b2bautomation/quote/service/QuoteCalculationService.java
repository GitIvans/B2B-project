package com.b2bautomation.quote.service;

import com.b2bautomation.quote.entity.DiscountType;
import com.b2bautomation.quote.entity.Quote;
import com.b2bautomation.quote.entity.QuoteItem;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class QuoteCalculationService {

    private static final int SCALE = 2;

    public void recalculateQuoteTotals(Quote quote) {
        BigDecimal subtotal = BigDecimal.ZERO;

        for (QuoteItem item : quote.getItems()) {
            recalculateLine(item);
            subtotal = subtotal.add(item.getLineTotal());
        }

        quote.setSubtotalAmount(scale(subtotal));

        BigDecimal total = applyDiscount(
                subtotal,
                quote.getDiscountType(),
                quote.getDiscountValue()
        );

        quote.setTotalAmount(scale(total));
    }

    public void recalculateLine(QuoteItem item) {
        BigDecimal unitPrice = safe(item.getUnitPriceSnapshot());
        BigDecimal quantity = BigDecimal.valueOf(item.getQuantity() != null ? item.getQuantity() : 0);

        BigDecimal lineBeforeDiscount = unitPrice.multiply(quantity);
        lineBeforeDiscount = scale(lineBeforeDiscount);

        item.setLineTotalBeforeDiscount(lineBeforeDiscount);

        BigDecimal lineAfterDiscount = applyDiscount(
                lineBeforeDiscount,
                item.getDiscountType(),
                item.getDiscountValue()
        );

        item.setLineTotal(scale(lineAfterDiscount));
    }

    private BigDecimal applyDiscount(BigDecimal baseAmount,
                                     DiscountType discountType,
                                     BigDecimal discountValue) {
        BigDecimal amount = safe(baseAmount);
        DiscountType type = discountType != null ? discountType : DiscountType.NONE;
        BigDecimal value = safe(discountValue);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        return switch (type) {
            case NONE -> amount;
            case PERCENT -> applyPercentDiscount(amount, value);
            case FIXED -> applyFixedDiscount(amount, value);
        };
    }

    private BigDecimal applyPercentDiscount(BigDecimal amount, BigDecimal percent) {
        if (percent.compareTo(BigDecimal.ZERO) < 0 || percent.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Percent discount must be between 0 and 100");
        }

        BigDecimal discountAmount = amount
                .multiply(percent)
                .divide(BigDecimal.valueOf(100), SCALE, RoundingMode.HALF_UP);

        BigDecimal result = amount.subtract(discountAmount);
        return result.max(BigDecimal.ZERO);
    }

    private BigDecimal applyFixedDiscount(BigDecimal amount, BigDecimal discount) {
        if (discount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Fixed discount cannot be negative");
        }

        BigDecimal result = amount.subtract(discount);
        return result.max(BigDecimal.ZERO);
    }

    private BigDecimal safe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private BigDecimal scale(BigDecimal value) {
        return safe(value).setScale(SCALE, RoundingMode.HALF_UP);
    }
}