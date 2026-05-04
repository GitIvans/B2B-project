package com.b2bautomation.quote.controller;

import com.b2bautomation.quote.dto.*;
import com.b2bautomation.quote.service.QuoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quotes")
public class QuoteController {

    private final QuoteService quoteService;

    public QuoteController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuoteResponse createQuote(@Valid @RequestBody CreateQuoteRequest request) {
        return quoteService.createQuote(request);
    }

    @GetMapping
    public List<QuoteResponse> getAllQuotes() {
        return quoteService.getAllQuotes();
    }

    @GetMapping("/{id}")
    public QuoteResponse getQuoteById(@PathVariable("id") Long id) {
        return quoteService.getQuoteById(id);
    }

    @PutMapping("/{id}")
    public QuoteResponse updateQuote(@PathVariable("id") Long id,
                                     @Valid @RequestBody UpdateQuoteRequest request) {
        return quoteService.updateQuote(id, request);
    }

    @PatchMapping("/{id}/discount")
    public QuoteResponse updateQuoteDiscount(@PathVariable("id") Long id,
                                             @Valid @RequestBody UpdateQuoteDiscountRequest request) {
        return quoteService.updateQuoteDiscount(id, request);
    }

    @PostMapping("/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public QuoteResponse addItem(@PathVariable("id") Long id,
                                 @Valid @RequestBody AddQuoteItemRequest request) {
        return quoteService.addItem(id, request);
    }

    @PutMapping("/{quoteId}/items/{itemId}")
    public QuoteResponse updateItem(@PathVariable("quoteId") Long quoteId,
                                    @PathVariable("itemId") Long itemId,
                                    @Valid @RequestBody UpdateQuoteItemRequest request) {
        return quoteService.updateItem(quoteId, itemId, request);
    }

    @DeleteMapping("/{quoteId}/items/{itemId}")
    public QuoteResponse removeItem(@PathVariable("quoteId") Long quoteId,
                                    @PathVariable("itemId") Long itemId) {
        return quoteService.removeItem(quoteId, itemId);
    }

    @PostMapping("/{id}/submit")
    public QuoteResponse submitQuote(@PathVariable("id") Long id,
                                     @RequestParam(name = "changedBy") Long changedBy) {
        return quoteService.submitQuote(id, changedBy);
    }

    @PostMapping("/{id}/approve")
    public QuoteResponse approveQuote(@PathVariable("id") Long id,
                                      @Valid @RequestBody ChangeQuoteStatusRequest request) {
        return quoteService.approveQuote(id, request.getChangedBy(), request.getComment());
    }

    @PostMapping("/{id}/reject")
    public QuoteResponse rejectQuote(@PathVariable("id") Long id,
                                     @Valid @RequestBody ChangeQuoteStatusRequest request) {
        return quoteService.rejectQuote(id, request.getChangedBy(), request.getComment());
    }
}