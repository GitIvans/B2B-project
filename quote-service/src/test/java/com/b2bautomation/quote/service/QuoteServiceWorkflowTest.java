package com.b2bautomation.quote.service;

import com.b2bautomation.quote.client.AuthServiceClient;
import com.b2bautomation.quote.client.CatalogServiceClient;
import com.b2bautomation.quote.client.NotificationServiceClient;
import com.b2bautomation.quote.client.UserClientResponse;
import com.b2bautomation.quote.dto.QuoteResponse;
import com.b2bautomation.quote.entity.DiscountType;
import com.b2bautomation.quote.entity.Quote;
import com.b2bautomation.quote.entity.QuoteItem;
import com.b2bautomation.quote.entity.QuoteStatus;
import com.b2bautomation.quote.repository.QuoteItemRepository;
import com.b2bautomation.quote.repository.QuoteRepository;
import com.b2bautomation.quote.repository.QuoteStatusHistoryRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class QuoteServiceWorkflowTest {

    private final QuoteRepository quoteRepository = mock(QuoteRepository.class);
    private final QuoteItemRepository quoteItemRepository = mock(QuoteItemRepository.class);
    private final QuoteStatusHistoryRepository statusHistoryRepository = mock(QuoteStatusHistoryRepository.class);
    private final CatalogServiceClient catalogServiceClient = mock(CatalogServiceClient.class);
    private final AuthServiceClient authServiceClient = mock(AuthServiceClient.class);
    private final NotificationServiceClient notificationServiceClient = mock(NotificationServiceClient.class);
    private final QuoteCalculationService calculationService = new QuoteCalculationService();

    private final QuoteService quoteService = new QuoteService(
            quoteRepository,
            quoteItemRepository,
            statusHistoryRepository,
            catalogServiceClient,
            authServiceClient,
            notificationServiceClient,
            calculationService
    );

    @Test
    void submittedQuoteCanBeApproved() {
        Quote quote = draftQuoteWithItem();
        when(quoteRepository.findById(1L)).thenReturn(Optional.of(quote));
        when(quoteRepository.save(any(Quote.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(authServiceClient.getAllUsers()).thenReturn(List.of(approverUser()));

        QuoteResponse submitted = quoteService.submitQuote(1L, 10L);
        QuoteResponse approved = quoteService.approveQuote(1L, 20L, "Approved for customer");

        assertThat(submitted.getStatus()).isEqualTo(QuoteStatus.SUBMITTED);
        assertThat(approved.getStatus()).isEqualTo(QuoteStatus.APPROVED);
        assertThat(approved.getApproverComment()).isEqualTo("Approved for customer");
        verify(statusHistoryRepository, times(2)).save(any());
        verify(notificationServiceClient).createNotification(
                10L,
                "QUOTE_SUBMITTED",
                "Quote submitted",
                "Quote Q-0001 was submitted for approval",
                "QUOTE",
                1L
        );
        verify(notificationServiceClient).createNotification(
                20L,
                "QUOTE_APPROVED",
                "Quote approved",
                "Quote Q-0001 was approved",
                "QUOTE",
                1L
        );
    }

    private UserClientResponse approverUser() {
        UserClientResponse user = new UserClientResponse();
        user.setId(20L);
        user.setUsername("director");
        user.setRoles(Set.of("APPROVER"));
        return user;
    }

    private Quote draftQuoteWithItem() {
        Quote quote = new Quote();
        setId(quote, 1L);
        quote.setQuoteNumber("Q-0001");
        quote.setCustomerCompanyName("Acme Ltd");
        quote.setContactPerson("Anna Buyer");
        quote.setStatus(QuoteStatus.DRAFT);
        quote.setCreatedBy(10L);
        quote.setDiscountType(DiscountType.NONE);
        quote.setDiscountValue(BigDecimal.ZERO);

        QuoteItem item = new QuoteItem();
        item.setProductId(100L);
        item.setProductNameSnapshot("Laptop");
        item.setProductSkuSnapshot("LAP-001");
        item.setUnitPriceSnapshot(new BigDecimal("1000.00"));
        item.setQuantity(1);
        item.setDiscountType(DiscountType.NONE);
        item.setDiscountValue(BigDecimal.ZERO);
        calculationService.recalculateLine(item);
        quote.addItem(item);
        calculationService.recalculateQuoteTotals(quote);

        return quote;
    }

    private void setId(Quote quote, Long id) {
        try {
            Field field = Quote.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(quote, id);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
