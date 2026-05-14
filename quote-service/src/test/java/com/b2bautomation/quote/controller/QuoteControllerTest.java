package com.b2bautomation.quote.controller;

import com.b2bautomation.quote.dto.AddQuoteItemRequest;
import com.b2bautomation.quote.dto.ChangeQuoteStatusRequest;
import com.b2bautomation.quote.dto.CreateQuoteRequest;
import com.b2bautomation.quote.dto.QuoteResponse;
import com.b2bautomation.quote.dto.UpdateQuoteDiscountRequest;
import com.b2bautomation.quote.dto.UpdateQuoteItemRequest;
import com.b2bautomation.quote.dto.UpdateQuoteRequest;
import com.b2bautomation.quote.entity.QuoteStatus;
import com.b2bautomation.quote.service.QuoteService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class QuoteControllerTest {

    private final QuoteService quoteService = mock(QuoteService.class);
    private final QuoteController controller = new QuoteController(quoteService);

    @Test
    void createsAndReadsQuotes() {
        CreateQuoteRequest createRequest = new CreateQuoteRequest();
        when(quoteService.createQuote(createRequest)).thenReturn(quote(1L, QuoteStatus.DRAFT));
        when(quoteService.getAllQuotes()).thenReturn(List.of(quote(1L, QuoteStatus.DRAFT)));
        when(quoteService.getQuoteById(1L)).thenReturn(quote(1L, QuoteStatus.DRAFT));

        assertThat(controller.createQuote(createRequest).getStatus()).isEqualTo(QuoteStatus.DRAFT);
        assertThat(controller.getAllQuotes()).hasSize(1);
        assertThat(controller.getQuoteById(1L).getId()).isEqualTo(1L);
        verify(quoteService).createQuote(createRequest);
        verify(quoteService).getAllQuotes();
        verify(quoteService).getQuoteById(1L);
    }

    @Test
    void updatesQuoteHeaderDiscountAndItems() {
        UpdateQuoteRequest updateRequest = new UpdateQuoteRequest();
        UpdateQuoteDiscountRequest discountRequest = new UpdateQuoteDiscountRequest();
        AddQuoteItemRequest addItemRequest = new AddQuoteItemRequest();
        UpdateQuoteItemRequest updateItemRequest = new UpdateQuoteItemRequest();
        when(quoteService.updateQuote(1L, updateRequest)).thenReturn(quote(1L, QuoteStatus.DRAFT));
        when(quoteService.updateQuoteDiscount(1L, discountRequest)).thenReturn(quote(1L, QuoteStatus.DRAFT));
        when(quoteService.addItem(1L, addItemRequest)).thenReturn(quote(1L, QuoteStatus.DRAFT));
        when(quoteService.updateItem(1L, 5L, updateItemRequest)).thenReturn(quote(1L, QuoteStatus.DRAFT));
        when(quoteService.removeItem(1L, 5L)).thenReturn(quote(1L, QuoteStatus.DRAFT));

        assertThat(controller.updateQuote(1L, updateRequest).getId()).isEqualTo(1L);
        assertThat(controller.updateQuoteDiscount(1L, discountRequest).getId()).isEqualTo(1L);
        assertThat(controller.addItem(1L, addItemRequest).getId()).isEqualTo(1L);
        assertThat(controller.updateItem(1L, 5L, updateItemRequest).getId()).isEqualTo(1L);
        assertThat(controller.removeItem(1L, 5L).getId()).isEqualTo(1L);
        verify(quoteService).updateQuote(1L, updateRequest);
        verify(quoteService).updateQuoteDiscount(1L, discountRequest);
        verify(quoteService).addItem(1L, addItemRequest);
        verify(quoteService).updateItem(1L, 5L, updateItemRequest);
        verify(quoteService).removeItem(1L, 5L);
    }

    @Test
    void changesQuoteStatuses() {
        ChangeQuoteStatusRequest request = new ChangeQuoteStatusRequest();
        request.setChangedBy(2L);
        request.setComment("ok");
        when(quoteService.submitQuote(1L, 2L)).thenReturn(quote(1L, QuoteStatus.SUBMITTED));
        when(quoteService.approveQuote(1L, 2L, "ok")).thenReturn(quote(1L, QuoteStatus.APPROVED));
        when(quoteService.rejectQuote(1L, 2L, "ok")).thenReturn(quote(1L, QuoteStatus.REJECTED));

        assertThat(controller.submitQuote(1L, 2L).getStatus()).isEqualTo(QuoteStatus.SUBMITTED);
        assertThat(controller.approveQuote(1L, request).getStatus()).isEqualTo(QuoteStatus.APPROVED);
        assertThat(controller.rejectQuote(1L, request).getStatus()).isEqualTo(QuoteStatus.REJECTED);
        verify(quoteService).submitQuote(1L, 2L);
        verify(quoteService).approveQuote(1L, 2L, "ok");
        verify(quoteService).rejectQuote(1L, 2L, "ok");
    }

    private QuoteResponse quote(Long id, QuoteStatus status) {
        return new QuoteResponse(id, "Q-00001", "Acme", "John", "john@example.com", null, null, null, status, BigDecimal.TEN, "NONE", BigDecimal.ZERO, BigDecimal.TEN, null, 1L, null, null, null, List.of());
    }
}
