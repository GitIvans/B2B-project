package com.b2bautomation.quote.service;

import com.b2bautomation.quote.entity.DiscountType;
import com.b2bautomation.quote.entity.Quote;
import com.b2bautomation.quote.entity.QuoteItem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QuoteCalculationServiceTest {

    private final QuoteCalculationService calculationService = new QuoteCalculationService();

    @Test
    void recalculatesLineWithPercentDiscount() {
        QuoteItem item = item("100.00", 3, DiscountType.PERCENT, "10.00");

        calculationService.recalculateLine(item);

        assertThat(item.getLineTotalBeforeDiscount()).isEqualByComparingTo("300.00");
        assertThat(item.getLineTotal()).isEqualByComparingTo("270.00");
    }

    @Test
    void fixedDiscountCannotReduceLineBelowZero() {
        QuoteItem item = item("50.00", 1, DiscountType.FIXED, "100.00");

        calculationService.recalculateLine(item);

        assertThat(item.getLineTotalBeforeDiscount()).isEqualByComparingTo("50.00");
        assertThat(item.getLineTotal()).isEqualByComparingTo("0.00");
    }

    @Test
    void recalculatesQuoteTotalsWithQuoteLevelDiscount() {
        Quote quote = new Quote();
        quote.setDiscountType(DiscountType.PERCENT);
        quote.setDiscountValue(new BigDecimal("20.00"));
        quote.addItem(item("100.00", 2, DiscountType.NONE, "0.00"));
        quote.addItem(item("50.00", 1, DiscountType.NONE, "0.00"));

        calculationService.recalculateQuoteTotals(quote);

        assertThat(quote.getSubtotalAmount()).isEqualByComparingTo("250.00");
        assertThat(quote.getTotalAmount()).isEqualByComparingTo("200.00");
    }

    @Test
    void rejectsInvalidPercentDiscount() {
        QuoteItem item = item("100.00", 1, DiscountType.PERCENT, "101.00");

        assertThatThrownBy(() -> calculationService.recalculateLine(item))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Percent discount must be between 0 and 100");
    }

    private QuoteItem item(String unitPrice, int quantity, DiscountType discountType, String discountValue) {
        QuoteItem item = new QuoteItem();
        item.setUnitPriceSnapshot(new BigDecimal(unitPrice));
        item.setQuantity(quantity);
        item.setDiscountType(discountType);
        item.setDiscountValue(new BigDecimal(discountValue));
        return item;
    }
}
