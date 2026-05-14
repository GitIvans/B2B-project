package com.b2bautomation.quote.service;

import com.b2bautomation.quote.client.AuthServiceClient;
import com.b2bautomation.quote.client.CatalogServiceClient;
import com.b2bautomation.quote.client.NotificationServiceClient;
import com.b2bautomation.quote.entity.DiscountType;
import com.b2bautomation.quote.entity.Quote;
import com.b2bautomation.quote.entity.QuoteItem;
import com.b2bautomation.quote.entity.QuoteStatus;
import com.b2bautomation.quote.repository.QuoteItemRepository;
import com.b2bautomation.quote.repository.QuoteRepository;
import com.b2bautomation.quote.repository.QuoteStatusHistoryRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class QuoteServiceValidationTest {

    private final QuoteRepository quoteRepository = mock(QuoteRepository.class);
    private final QuoteService quoteService = new QuoteService(
            quoteRepository,
            mock(QuoteItemRepository.class),
            mock(QuoteStatusHistoryRepository.class),
            mock(CatalogServiceClient.class),
            mock(AuthServiceClient.class),
            mock(NotificationServiceClient.class),
            new QuoteCalculationService()
    );

    @Test
    void cannotSubmitQuoteWithoutItems() {
        Quote quote = quote(QuoteStatus.DRAFT);
        when(quoteRepository.findById(1L)).thenReturn(Optional.of(quote));

        assertThatThrownBy(() -> quoteService.submitQuote(1L, 10L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cannot submit quote without items");
    }

    @Test
    void cannotApproveQuoteThatIsNotSubmitted() {
        Quote quote = quote(QuoteStatus.DRAFT);
        quote.addItem(item());
        when(quoteRepository.findById(1L)).thenReturn(Optional.of(quote));

        assertThatThrownBy(() -> quoteService.approveQuote(1L, 20L, "Approved"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Only SUBMITTED quote can be approved");
    }

    @Test
    void cannotEditApprovedQuote() {
        Quote quote = quote(QuoteStatus.APPROVED);
        when(quoteRepository.findById(1L)).thenReturn(Optional.of(quote));

        assertThatThrownBy(() -> quoteService.removeItem(1L, 100L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Only DRAFT quote can be edited");
    }

    private Quote quote(QuoteStatus status) {
        Quote quote = new Quote();
        quote.setQuoteNumber("Q-0001");
        quote.setCustomerCompanyName("Acme Ltd");
        quote.setContactPerson("Anna Buyer");
        quote.setStatus(status);
        quote.setCreatedBy(10L);
        quote.setDiscountType(DiscountType.NONE);
        quote.setDiscountValue(BigDecimal.ZERO);
        return quote;
    }

    private QuoteItem item() {
        QuoteItem item = new QuoteItem();
        item.setProductId(100L);
        item.setProductNameSnapshot("Laptop");
        item.setProductSkuSnapshot("LAP-001");
        item.setUnitPriceSnapshot(new BigDecimal("1000.00"));
        item.setQuantity(1);
        item.setDiscountType(DiscountType.NONE);
        item.setDiscountValue(BigDecimal.ZERO);
        return item;
    }
}
