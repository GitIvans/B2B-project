package com.b2bautomation.quote.service;

import com.b2bautomation.quote.client.AuthServiceClient;
import com.b2bautomation.quote.client.CatalogProductResponse;
import com.b2bautomation.quote.client.CatalogServiceClient;
import com.b2bautomation.quote.client.NotificationServiceClient;
import com.b2bautomation.quote.dto.AddQuoteItemRequest;
import com.b2bautomation.quote.dto.CreateQuoteItemRequest;
import com.b2bautomation.quote.dto.CreateQuoteRequest;
import com.b2bautomation.quote.dto.QuoteResponse;
import com.b2bautomation.quote.dto.UpdateQuoteDiscountRequest;
import com.b2bautomation.quote.dto.UpdateQuoteItemRequest;
import com.b2bautomation.quote.dto.UpdateQuoteRequest;
import com.b2bautomation.quote.entity.DiscountType;
import com.b2bautomation.quote.entity.Quote;
import com.b2bautomation.quote.entity.QuoteItem;
import com.b2bautomation.quote.entity.QuoteStatus;
import com.b2bautomation.quote.repository.QuoteItemRepository;
import com.b2bautomation.quote.repository.QuoteRepository;
import com.b2bautomation.quote.repository.QuoteStatusHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class QuoteServiceEditingTest {

    private final QuoteRepository quoteRepository = mock(QuoteRepository.class);
    private final QuoteItemRepository quoteItemRepository = mock(QuoteItemRepository.class);
    private final QuoteStatusHistoryRepository statusHistoryRepository = mock(QuoteStatusHistoryRepository.class);
    private final CatalogServiceClient catalogServiceClient = mock(CatalogServiceClient.class);
    private final NotificationServiceClient notificationServiceClient = mock(NotificationServiceClient.class);
    private final QuoteCalculationService calculationService = new QuoteCalculationService();

    private QuoteService quoteService;

    @BeforeEach
    void setUp() {
        quoteService = new QuoteService(
                quoteRepository,
                quoteItemRepository,
                statusHistoryRepository,
                catalogServiceClient,
                mock(AuthServiceClient.class),
                notificationServiceClient,
                calculationService
        );
        when(quoteRepository.save(any(Quote.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createsQuoteWithProductSnapshotAndGeneratedNumber() {
        when(quoteRepository.count()).thenReturn(4L);
        when(catalogServiceClient.getProductById(100L)).thenReturn(product(true));
        CreateQuoteRequest request = createQuoteRequest();

        QuoteResponse response = quoteService.createQuote(request);

        assertThat(response.getQuoteNumber()).isEqualTo("Q-0005");
        assertThat(response.getStatus()).isEqualTo(QuoteStatus.DRAFT);
        assertThat(response.getCustomerCompanyName()).isEqualTo("Acme Ltd");
        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getItems().get(0).getProductSkuSnapshot()).isEqualTo("CRM-BASE");
        verify(statusHistoryRepository).save(any());
    }

    @Test
    void updatesDraftQuoteHeader() {
        Quote quote = draftQuoteWithItem();
        when(quoteRepository.findById(1L)).thenReturn(Optional.of(quote));
        UpdateQuoteRequest request = new UpdateQuoteRequest();
        request.setCustomerCompanyName(" Updated Acme ");
        request.setContactPerson(" Updated Buyer ");
        request.setContactEmail("updated@example.com");
        request.setValidUntil(LocalDate.now().plusDays(10));

        QuoteResponse response = quoteService.updateQuote(1L, request);

        assertThat(response.getCustomerCompanyName()).isEqualTo("Updated Acme");
        assertThat(response.getContactPerson()).isEqualTo("Updated Buyer");
        verify(notificationServiceClient).createAuditEvent(any(), any(), any(), any(), any(), any());
    }

    @Test
    void updatesQuoteDiscount() {
        Quote quote = draftQuoteWithItem();
        when(quoteRepository.findById(1L)).thenReturn(Optional.of(quote));
        UpdateQuoteDiscountRequest request = new UpdateQuoteDiscountRequest();
        request.setDiscountType("PERCENT");
        request.setDiscountValue(new BigDecimal("10.00"));

        QuoteResponse response = quoteService.updateQuoteDiscount(1L, request);

        assertThat(response.getDiscountType()).isEqualTo("PERCENT");
        assertThat(response.getTotalAmount()).isEqualByComparingTo("90.0000");
    }

    @Test
    void addsUpdatesAndRemovesQuoteItem() {
        Quote quote = draftQuoteWithItem();
        when(quoteRepository.findById(1L)).thenReturn(Optional.of(quote));
        when(catalogServiceClient.getProductById(200L)).thenReturn(product(true));
        AddQuoteItemRequest addRequest = new AddQuoteItemRequest();
        addRequest.setProductId(200L);
        addRequest.setQuantity(2);
        addRequest.setDiscountType("FIXED");
        addRequest.setDiscountValue(new BigDecimal("5.00"));

        QuoteResponse afterAdd = quoteService.addItem(1L, addRequest);

        QuoteItem addedItem = quote.getItems().get(1);
        setId(addedItem, 2000L);
        UpdateQuoteItemRequest updateRequest = new UpdateQuoteItemRequest();
        updateRequest.setQuantity(3);
        updateRequest.setDiscountType("NONE");
        updateRequest.setDiscountValue(BigDecimal.ZERO);

        QuoteResponse afterUpdate = quoteService.updateItem(1L, 2000L, updateRequest);
        QuoteResponse afterRemove = quoteService.removeItem(1L, 2000L);

        assertThat(afterAdd.getItems()).hasSize(2);
        assertThat(afterUpdate.getItems()).anyMatch(item -> item.getId() == 2000L && item.getQuantity() == 3);
        assertThat(afterRemove.getItems()).hasSize(1);
        verify(quoteItemRepository, times(2)).save(addedItem);
        verify(quoteItemRepository).delete(addedItem);
    }

    @Test
    void rejectsSubmittedQuoteAndNotifiesCreator() {
        Quote quote = draftQuoteWithItem();
        quote.setStatus(QuoteStatus.SUBMITTED);
        when(quoteRepository.findById(1L)).thenReturn(Optional.of(quote));

        QuoteResponse response = quoteService.rejectQuote(1L, 20L, "Needs changes");

        assertThat(response.getStatus()).isEqualTo(QuoteStatus.REJECTED);
        assertThat(response.getApproverComment()).isEqualTo("Needs changes");
        verify(notificationServiceClient).createNotification(
                10L,
                "QUOTE_REJECTED",
                "Quote rejected",
                "Quote Q-0001 was rejected",
                "QUOTE",
                1L
        );
    }

    @Test
    void rejectsInvalidDiscountTypeInactiveProductAndMissingItem() {
        Quote quote = draftQuoteWithItem();
        when(quoteRepository.findById(1L)).thenReturn(Optional.of(quote));

        UpdateQuoteDiscountRequest badDiscount = new UpdateQuoteDiscountRequest();
        badDiscount.setDiscountType("WRONG");

        assertThatThrownBy(() -> quoteService.updateQuoteDiscount(1L, badDiscount))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid discount type: WRONG");

        when(catalogServiceClient.getProductById(200L)).thenReturn(product(false));
        AddQuoteItemRequest addInactive = new AddQuoteItemRequest();
        addInactive.setProductId(200L);
        addInactive.setQuantity(1);

        assertThatThrownBy(() -> quoteService.addItem(1L, addInactive))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product is inactive: 200");

        assertThatThrownBy(() -> quoteService.removeItem(1L, 404L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Quote item not found with id: 404");
    }

    @Test
    void rejectsMissingQuoteAndNonSubmittedReject() {
        when(quoteRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> quoteService.getQuoteById(404L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Quote not found with id: 404");

        Quote draft = draftQuoteWithItem();
        when(quoteRepository.findById(1L)).thenReturn(Optional.of(draft));

        assertThatThrownBy(() -> quoteService.rejectQuote(1L, 20L, "no"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Only SUBMITTED quote can be rejected");
    }

    private CreateQuoteRequest createQuoteRequest() {
        CreateQuoteItemRequest item = new CreateQuoteItemRequest();
        item.setProductId(100L);
        item.setQuantity(2);
        item.setDiscountType("NONE");
        item.setDiscountValue(BigDecimal.ZERO);

        CreateQuoteRequest request = new CreateQuoteRequest();
        request.setCustomerCompanyName(" Acme Ltd ");
        request.setContactPerson(" Anna Buyer ");
        request.setContactEmail("anna@example.com");
        request.setCreatedBy(10L);
        request.setItems(List.of(item));
        return request;
    }

    private Quote draftQuoteWithItem() {
        Quote quote = new Quote();
        setId(quote, 1L);
        quote.setQuoteNumber("Q-0001");
        quote.setCustomerCompanyName("Acme Ltd");
        quote.setContactPerson("Anna Buyer");
        quote.setContactEmail("anna@example.com");
        quote.setStatus(QuoteStatus.DRAFT);
        quote.setCreatedBy(10L);
        quote.setDiscountType(DiscountType.NONE);
        quote.setDiscountValue(BigDecimal.ZERO);

        QuoteItem item = new QuoteItem();
        setId(item, 1000L);
        item.setProductId(100L);
        item.setProductNameSnapshot("CRM Base");
        item.setProductSkuSnapshot("CRM-BASE");
        item.setUnitPriceSnapshot(new BigDecimal("100.00"));
        item.setQuantity(1);
        item.setDiscountType(DiscountType.NONE);
        item.setDiscountValue(BigDecimal.ZERO);
        calculationService.recalculateLine(item);
        quote.addItem(item);
        calculationService.recalculateQuoteTotals(quote);
        return quote;
    }

    private CatalogProductResponse product(boolean active) {
        CatalogProductResponse product = new CatalogProductResponse();
        product.setId(active ? 100L : 200L);
        product.setSku("CRM-BASE");
        product.setName("CRM Base");
        product.setUnitPrice(new BigDecimal("100.00"));
        product.setActive(active);
        return product;
    }

    private void setId(Object target, Long id) {
        try {
            Field field = target.getClass().getDeclaredField("id");
            field.setAccessible(true);
            field.set(target, id);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
