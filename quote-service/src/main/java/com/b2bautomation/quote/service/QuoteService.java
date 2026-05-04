package com.b2bautomation.quote.service;

import com.b2bautomation.quote.client.CatalogProductResponse;
import com.b2bautomation.quote.client.CatalogServiceClient;
import com.b2bautomation.quote.client.AuthServiceClient;
import com.b2bautomation.quote.client.NotificationServiceClient;
import com.b2bautomation.quote.client.UserClientResponse;
import com.b2bautomation.quote.dto.*;
import com.b2bautomation.quote.entity.*;
import com.b2bautomation.quote.repository.QuoteItemRepository;
import com.b2bautomation.quote.repository.QuoteRepository;
import com.b2bautomation.quote.repository.QuoteStatusHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class QuoteService {

    private final QuoteRepository quoteRepository;
    private final QuoteItemRepository quoteItemRepository;
    private final QuoteStatusHistoryRepository quoteStatusHistoryRepository;
    private final CatalogServiceClient catalogServiceClient;
    private final AuthServiceClient authServiceClient;
    private final NotificationServiceClient notificationServiceClient;
    private final QuoteCalculationService quoteCalculationService;

    public QuoteService(QuoteRepository quoteRepository,
                        QuoteItemRepository quoteItemRepository,
                        QuoteStatusHistoryRepository quoteStatusHistoryRepository,
                        CatalogServiceClient catalogServiceClient,
                        AuthServiceClient authServiceClient,
                        NotificationServiceClient notificationServiceClient,
                        QuoteCalculationService quoteCalculationService) {
        this.quoteRepository = quoteRepository;
        this.quoteItemRepository = quoteItemRepository;
        this.quoteStatusHistoryRepository = quoteStatusHistoryRepository;
        this.catalogServiceClient = catalogServiceClient;
        this.authServiceClient = authServiceClient;
        this.notificationServiceClient = notificationServiceClient;
        this.quoteCalculationService = quoteCalculationService;
    }

    @Transactional
    public QuoteResponse createQuote(CreateQuoteRequest request) {
        Quote quote = new Quote();
        quote.setQuoteNumber(generateQuoteNumber());
        quote.setCustomerCompanyName(request.getCustomerCompanyName().trim());
        quote.setContactPerson(request.getContactPerson().trim());
        quote.setContactEmail(request.getContactEmail());
        quote.setContactPhone(request.getContactPhone());
        quote.setAddress(request.getAddress());
        quote.setComment(request.getComment());
        quote.setStatus(QuoteStatus.DRAFT);
        quote.setValidUntil(request.getValidUntil());
        quote.setCreatedBy(request.getCreatedBy());
        quote.setDiscountType(parseDiscountType(request.getDiscountType()));
        quote.setDiscountValue(safe(request.getDiscountValue()));

        if (request.getItems() != null) {
            for (CreateQuoteItemRequest itemRequest : request.getItems()) {
                QuoteItem item = buildQuoteItemFromRequest(itemRequest);
                quote.addItem(item);
            }
        }

        quoteCalculationService.recalculateQuoteTotals(quote);
        Quote savedQuote = quoteRepository.save(quote);

        QuoteStatusHistory history = new QuoteStatusHistory();
        history.setQuoteId(savedQuote.getId());
        history.setOldStatus(null);
        history.setNewStatus(QuoteStatus.DRAFT);
        history.setChangedBy(savedQuote.getCreatedBy());
        history.setComment("Quote created");
        quoteStatusHistoryRepository.save(history);

        notificationServiceClient.createAuditEvent(
                "QUOTE",
                savedQuote.getId(),
                "QUOTE_CREATED",
                savedQuote.getCreatedBy(),
                "system",
                Map.of(
                        "quoteNumber", savedQuote.getQuoteNumber(),
                        "status", savedQuote.getStatus().name(),
                        "subtotalAmount", savedQuote.getSubtotalAmount(),
                        "discountType", savedQuote.getDiscountType().name(),
                        "discountValue", savedQuote.getDiscountValue(),
                        "totalAmount", savedQuote.getTotalAmount(),
                        "itemsCount", savedQuote.getItems().size()
                )
        );

        return mapToResponse(savedQuote);
    }

    @Transactional(readOnly = true)
    public List<QuoteResponse> getAllQuotes() {
        return quoteRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public QuoteResponse getQuoteById(Long id) {
        Quote quote = quoteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Quote not found with id: " + id));
        return mapToResponse(quote);
    }

    @Transactional
    public QuoteResponse updateQuote(Long quoteId, UpdateQuoteRequest request) {
        Quote quote = getEditableQuote(quoteId);

        quote.setCustomerCompanyName(request.getCustomerCompanyName().trim());
        quote.setContactPerson(request.getContactPerson().trim());
        quote.setContactEmail(request.getContactEmail());
        quote.setContactPhone(request.getContactPhone());
        quote.setAddress(request.getAddress());
        quote.setComment(request.getComment());
        quote.setValidUntil(request.getValidUntil());

        quoteCalculationService.recalculateQuoteTotals(quote);
        Quote savedQuote = quoteRepository.save(quote);

        notificationServiceClient.createAuditEvent(
                "QUOTE",
                savedQuote.getId(),
                "QUOTE_UPDATED",
                savedQuote.getCreatedBy(),
                "system",
                Map.of(
                        "quoteNumber", savedQuote.getQuoteNumber(),
                        "status", savedQuote.getStatus().name()
                )
        );

        return mapToResponse(savedQuote);
    }

    @Transactional
    public QuoteResponse updateQuoteDiscount(Long quoteId, UpdateQuoteDiscountRequest request) {
        Quote quote = getEditableQuote(quoteId);

        quote.setDiscountType(parseDiscountType(request.getDiscountType()));
        quote.setDiscountValue(safe(request.getDiscountValue()));

        quoteCalculationService.recalculateQuoteTotals(quote);
        Quote savedQuote = quoteRepository.save(quote);

        notificationServiceClient.createAuditEvent(
                "QUOTE",
                savedQuote.getId(),
                "QUOTE_DISCOUNT_UPDATED",
                savedQuote.getCreatedBy(),
                "system",
                Map.of(
                        "quoteNumber", savedQuote.getQuoteNumber(),
                        "discountType", savedQuote.getDiscountType().name(),
                        "discountValue", savedQuote.getDiscountValue(),
                        "subtotalAmount", savedQuote.getSubtotalAmount(),
                        "totalAmount", savedQuote.getTotalAmount()
                )
        );

        return mapToResponse(savedQuote);
    }

    @Transactional
    public QuoteResponse addItem(Long quoteId, AddQuoteItemRequest request) {
        Quote quote = getEditableQuote(quoteId);

        QuoteItem item = buildQuoteItem(
                request.getProductId(),
                request.getQuantity(),
                request.getDiscountType(),
                request.getDiscountValue()
        );

        item.setQuote(quote);
        quoteItemRepository.save(item);

        // Перезагружаем коллекцию вручную для корректного пересчёта
        quote.getItems().add(item);

        quoteCalculationService.recalculateQuoteTotals(quote);
        Quote savedQuote = quoteRepository.save(quote);

        notificationServiceClient.createAuditEvent(
                "QUOTE",
                savedQuote.getId(),
                "QUOTE_ITEM_ADDED",
                savedQuote.getCreatedBy(),
                "system",
                Map.of(
                        "quoteNumber", savedQuote.getQuoteNumber(),
                        "productId", item.getProductId(),
                        "productSku", item.getProductSkuSnapshot(),
                        "quantity", item.getQuantity()
                )
        );

        return mapToResponse(savedQuote);
    }

    @Transactional
    public QuoteResponse updateItem(Long quoteId, Long itemId, UpdateQuoteItemRequest request) {
        Quote quote = getEditableQuote(quoteId);
        QuoteItem item = getQuoteItem(quote, itemId);

        item.setQuantity(request.getQuantity());
        item.setDiscountType(parseDiscountType(request.getDiscountType()));
        item.setDiscountValue(safe(request.getDiscountValue()));

        quoteCalculationService.recalculateLine(item);
        quoteItemRepository.save(item);

        quoteCalculationService.recalculateQuoteTotals(quote);
        Quote savedQuote = quoteRepository.save(quote);

        notificationServiceClient.createAuditEvent(
                "QUOTE",
                savedQuote.getId(),
                "QUOTE_ITEM_UPDATED",
                savedQuote.getCreatedBy(),
                "system",
                Map.of(
                        "quoteNumber", savedQuote.getQuoteNumber(),
                        "itemId", item.getId(),
                        "productId", item.getProductId(),
                        "quantity", item.getQuantity(),
                        "discountType", item.getDiscountType().name(),
                        "discountValue", item.getDiscountValue()
                )
        );

        return mapToResponse(savedQuote);
    }

    @Transactional
    public QuoteResponse removeItem(Long quoteId, Long itemId) {
        Quote quote = getEditableQuote(quoteId);
        QuoteItem item = getQuoteItem(quote, itemId);

        quote.removeItem(item);
        quoteItemRepository.delete(item);

        quoteCalculationService.recalculateQuoteTotals(quote);
        Quote savedQuote = quoteRepository.save(quote);

        notificationServiceClient.createAuditEvent(
                "QUOTE",
                savedQuote.getId(),
                "QUOTE_ITEM_REMOVED",
                savedQuote.getCreatedBy(),
                "system",
                Map.of(
                        "quoteNumber", savedQuote.getQuoteNumber(),
                        "removedItemId", itemId,
                        "productId", item.getProductId()
                )
        );

        return mapToResponse(savedQuote);
    }

    @Transactional
    public QuoteResponse submitQuote(Long quoteId, Long changedBy) {
        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() -> new IllegalArgumentException("Quote not found with id: " + quoteId));

        if (quote.getStatus() != QuoteStatus.DRAFT) {
            throw new IllegalArgumentException("Only DRAFT quote can be submitted");
        }

        if (quote.getItems() == null || quote.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cannot submit quote without items");
        }

        quoteCalculationService.recalculateQuoteTotals(quote);

        QuoteStatus oldStatus = quote.getStatus();
        quote.setStatus(QuoteStatus.SUBMITTED);

        Quote savedQuote = quoteRepository.save(quote);
        saveStatusHistory(savedQuote.getId(), oldStatus, QuoteStatus.SUBMITTED, changedBy, "Quote submitted for approval");

        notificationServiceClient.createNotification(
                changedBy,
                "QUOTE_SUBMITTED",
                "Quote submitted",
                "Quote " + savedQuote.getQuoteNumber() + " was submitted for approval",
                "QUOTE",
                savedQuote.getId()
        );

        notifyApproversAboutSubmittedQuote(savedQuote, changedBy);

        notificationServiceClient.createAuditEvent(
                "QUOTE",
                savedQuote.getId(),
                "QUOTE_SUBMITTED",
                changedBy,
                "system",
                Map.of(
                        "oldStatus", oldStatus.name(),
                        "newStatus", QuoteStatus.SUBMITTED.name(),
                        "quoteNumber", savedQuote.getQuoteNumber()
                )
        );

        return mapToResponse(savedQuote);
    }

    @Transactional
    public QuoteResponse approveQuote(Long quoteId, Long changedBy, String comment) {
        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() -> new IllegalArgumentException("Quote not found with id: " + quoteId));

        if (quote.getStatus() != QuoteStatus.SUBMITTED) {
            throw new IllegalArgumentException("Only SUBMITTED quote can be approved");
        }

        QuoteStatus oldStatus = quote.getStatus();
        quote.setStatus(QuoteStatus.APPROVED);
        quote.setApproverComment(comment);

        Quote savedQuote = quoteRepository.save(quote);
        saveStatusHistory(savedQuote.getId(), oldStatus, QuoteStatus.APPROVED, changedBy, comment);

        notificationServiceClient.createNotification(
                changedBy,
                "QUOTE_APPROVED",
                "Quote approved",
                "Quote " + savedQuote.getQuoteNumber() + " was approved",
                "QUOTE",
                savedQuote.getId()
        );

        notifyUserIfDifferent(
                savedQuote.getCreatedBy(),
                changedBy,
                "QUOTE_APPROVED",
                "Quote approved",
                "Quote " + savedQuote.getQuoteNumber() + " was approved",
                "QUOTE",
                savedQuote.getId()
        );

        notificationServiceClient.createAuditEvent(
                "QUOTE",
                savedQuote.getId(),
                "QUOTE_APPROVED",
                changedBy,
                "system",
                Map.of(
                        "oldStatus", oldStatus.name(),
                        "newStatus", QuoteStatus.APPROVED.name(),
                        "quoteNumber", savedQuote.getQuoteNumber(),
                        "comment", comment
                )
        );

        return mapToResponse(savedQuote);
    }

    @Transactional
    public QuoteResponse rejectQuote(Long quoteId, Long changedBy, String comment) {
        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() -> new IllegalArgumentException("Quote not found with id: " + quoteId));

        if (quote.getStatus() != QuoteStatus.SUBMITTED) {
            throw new IllegalArgumentException("Only SUBMITTED quote can be rejected");
        }

        QuoteStatus oldStatus = quote.getStatus();
        quote.setStatus(QuoteStatus.REJECTED);
        quote.setApproverComment(comment);

        Quote savedQuote = quoteRepository.save(quote);
        saveStatusHistory(savedQuote.getId(), oldStatus, QuoteStatus.REJECTED, changedBy, comment);

        notificationServiceClient.createNotification(
                changedBy,
                "QUOTE_REJECTED",
                "Quote rejected",
                "Quote " + savedQuote.getQuoteNumber() + " was rejected",
                "QUOTE",
                savedQuote.getId()
        );

        notifyUserIfDifferent(
                savedQuote.getCreatedBy(),
                changedBy,
                "QUOTE_REJECTED",
                "Quote rejected",
                "Quote " + savedQuote.getQuoteNumber() + " was rejected",
                "QUOTE",
                savedQuote.getId()
        );

        notificationServiceClient.createAuditEvent(
                "QUOTE",
                savedQuote.getId(),
                "QUOTE_REJECTED",
                changedBy,
                "system",
                Map.of(
                        "oldStatus", oldStatus.name(),
                        "newStatus", QuoteStatus.REJECTED.name(),
                        "quoteNumber", savedQuote.getQuoteNumber(),
                        "comment", comment
                )
        );

        return mapToResponse(savedQuote);
    }

    private QuoteItem buildQuoteItemFromRequest(CreateQuoteItemRequest request) {
        return buildQuoteItem(
                request.getProductId(),
                request.getQuantity(),
                request.getDiscountType(),
                request.getDiscountValue()
        );
    }

    private QuoteItem buildQuoteItem(Long productId,
                                     Integer quantity,
                                     String discountType,
                                     BigDecimal discountValue) {
        CatalogProductResponse product = catalogServiceClient.getProductById(productId);

        if (Boolean.FALSE.equals(product.getActive())) {
            throw new IllegalArgumentException("Product is inactive: " + product.getId());
        }

        QuoteItem item = new QuoteItem();
        item.setProductId(product.getId());
        item.setProductNameSnapshot(product.getName());
        item.setProductSkuSnapshot(product.getSku());
        item.setUnitPriceSnapshot(product.getUnitPrice());
        item.setQuantity(quantity);
        item.setDiscountType(parseDiscountType(discountType));
        item.setDiscountValue(safe(discountValue));

        quoteCalculationService.recalculateLine(item);
        return item;
    }

    private Quote getEditableQuote(Long quoteId) {
        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() -> new IllegalArgumentException("Quote not found with id: " + quoteId));

        if (quote.getStatus() != QuoteStatus.DRAFT) {
            throw new IllegalArgumentException("Only DRAFT quote can be edited");
        }

        return quote;
    }

    private QuoteItem getQuoteItem(Quote quote, Long itemId) {
        return quote.getItems()
                .stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Quote item not found with id: " + itemId));
    }

    private void saveStatusHistory(Long quoteId,
                                   QuoteStatus oldStatus,
                                   QuoteStatus newStatus,
                                   Long changedBy,
                                   String comment) {
        QuoteStatusHistory history = new QuoteStatusHistory();
        history.setQuoteId(quoteId);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(changedBy);
        history.setComment(comment);
        quoteStatusHistoryRepository.save(history);
    }

    private void notifyApproversAboutSubmittedQuote(Quote quote, Long submittingUserId) {
        authServiceClient.getAllUsers()
                .stream()
                .filter(user -> user.getRoles() != null && user.getRoles().contains("APPROVER"))
                .filter(user -> !Objects.equals(user.getId(), submittingUserId))
                .forEach(user -> notificationServiceClient.createNotification(
                        user.getId(),
                        "QUOTE_PENDING_APPROVAL",
                        "Quote awaiting approval",
                        "Quote " + quote.getQuoteNumber() + " was submitted for your approval",
                        "QUOTE",
                        quote.getId()
                ));
    }

    private void notifyUserIfDifferent(Long recipientId,
                                       Long actorId,
                                       String type,
                                       String title,
                                       String message,
                                       String entityType,
                                       Long entityId) {
        if (recipientId == null || Objects.equals(recipientId, actorId)) {
            return;
        }

        notificationServiceClient.createNotification(
                recipientId,
                type,
                title,
                message,
                entityType,
                entityId
        );
    }

    private DiscountType parseDiscountType(String value) {
        if (value == null || value.isBlank()) {
            return DiscountType.NONE;
        }

        try {
            return DiscountType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid discount type: " + value);
        }
    }

    private BigDecimal safe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private String generateQuoteNumber() {
        long count = quoteRepository.count() + 1;
        return String.format("Q-%04d", count);
    }

    private QuoteResponse mapToResponse(Quote quote) {
        List<QuoteItemResponse> items = new ArrayList<>();

        if (quote.getItems() != null) {
            items = quote.getItems()
                    .stream()
                    .map(item -> new QuoteItemResponse(
                            item.getId(),
                            item.getProductId(),
                            item.getProductNameSnapshot(),
                            item.getProductSkuSnapshot(),
                            item.getUnitPriceSnapshot(),
                            item.getQuantity(),
                            item.getDiscountType().name(),
                            item.getDiscountValue(),
                            item.getLineTotalBeforeDiscount(),
                            item.getLineTotal()
                    ))
                    .toList();
        }

        return new QuoteResponse(
                quote.getId(),
                quote.getQuoteNumber(),
                quote.getCustomerCompanyName(),
                quote.getContactPerson(),
                quote.getContactEmail(),
                quote.getContactPhone(),
                quote.getAddress(),
                quote.getComment(),
                quote.getStatus(),
                quote.getSubtotalAmount(),
                quote.getDiscountType().name(),
                quote.getDiscountValue(),
                quote.getTotalAmount(),
                quote.getValidUntil(),
                quote.getCreatedBy(),
                quote.getApproverComment(),
                quote.getCreatedAt(),
                quote.getUpdatedAt(),
                items
        );
    }
}
