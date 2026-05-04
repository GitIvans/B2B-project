package com.b2bautomation.gateway.client;

import com.b2bautomation.gateway.dto.AddQuoteItemForm;
import com.b2bautomation.gateway.dto.ChangeQuoteStatusForm;
import com.b2bautomation.gateway.dto.CreateQuoteForm;
import com.b2bautomation.gateway.dto.QuoteViewDto;
import com.b2bautomation.gateway.dto.UpdateQuoteDiscountForm;
import com.b2bautomation.gateway.dto.UpdateQuoteHeaderForm;
import com.b2bautomation.gateway.dto.UpdateQuoteItemForm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
public class QuoteServiceClient {

    private final RestTemplate restTemplate;
    private final String quoteServiceBaseUrl;

    public QuoteServiceClient(RestTemplate restTemplate,
                              @Value("${quote-service.base-url}") String quoteServiceBaseUrl) {
        this.restTemplate = restTemplate;
        this.quoteServiceBaseUrl = quoteServiceBaseUrl;
    }

    public List<QuoteViewDto> getAllQuotes() {
        return restTemplate.exchange(
                quoteServiceBaseUrl + "/api/quotes",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<QuoteViewDto>>() {}
        ).getBody();
    }

    public QuoteViewDto getQuoteById(Long id) {
        return restTemplate.getForObject(
                quoteServiceBaseUrl + "/api/quotes/" + id,
                QuoteViewDto.class
        );
    }

    public QuoteViewDto createQuote(CreateQuoteForm form) {
        HttpEntity<CreateQuoteForm> request = new HttpEntity<>(form);

        return restTemplate.postForObject(
                quoteServiceBaseUrl + "/api/quotes",
                request,
                QuoteViewDto.class
        );
    }

    public QuoteViewDto updateQuoteHeader(Long quoteId, UpdateQuoteHeaderForm form) {
        HttpEntity<UpdateQuoteHeaderForm> request = new HttpEntity<>(form);

        return restTemplate.exchange(
                quoteServiceBaseUrl + "/api/quotes/" + quoteId,
                HttpMethod.PUT,
                request,
                QuoteViewDto.class
        ).getBody();
    }

    public QuoteViewDto addItem(Long quoteId, AddQuoteItemForm form) {
        HttpEntity<AddQuoteItemForm> request = new HttpEntity<>(form);

        return restTemplate.postForObject(
                quoteServiceBaseUrl + "/api/quotes/" + quoteId + "/items",
                request,
                QuoteViewDto.class
        );
    }

    public QuoteViewDto updateItem(Long quoteId, Long itemId, UpdateQuoteItemForm form) {
        HttpEntity<UpdateQuoteItemForm> request = new HttpEntity<>(form);

        return restTemplate.exchange(
                quoteServiceBaseUrl + "/api/quotes/" + quoteId + "/items/" + itemId,
                HttpMethod.PUT,
                request,
                QuoteViewDto.class
        ).getBody();
    }

    public QuoteViewDto updateQuoteDiscount(Long quoteId, UpdateQuoteDiscountForm form) {
        HttpEntity<UpdateQuoteDiscountForm> request = new HttpEntity<>(form);

        return restTemplate.exchange(
                quoteServiceBaseUrl + "/api/quotes/" + quoteId + "/discount",
                HttpMethod.PATCH,
                request,
                QuoteViewDto.class
        ).getBody();
    }

    public void removeItem(Long quoteId, Long itemId) {
        restTemplate.exchange(
                quoteServiceBaseUrl + "/api/quotes/" + quoteId + "/items/" + itemId,
                HttpMethod.DELETE,
                null,
                QuoteViewDto.class
        );
    }

    public QuoteViewDto submitQuote(Long quoteId, Long changedBy) {
        return restTemplate.postForObject(
                quoteServiceBaseUrl + "/api/quotes/" + quoteId + "/submit?changedBy=" + changedBy,
                null,
                QuoteViewDto.class
        );
    }

    public QuoteViewDto approveQuote(Long quoteId, ChangeQuoteStatusForm form) {
        HttpEntity<ChangeQuoteStatusForm> request = new HttpEntity<>(form);

        return restTemplate.postForObject(
                quoteServiceBaseUrl + "/api/quotes/" + quoteId + "/approve",
                request,
                QuoteViewDto.class
        );
    }

    public QuoteViewDto rejectQuote(Long quoteId, ChangeQuoteStatusForm form) {
        HttpEntity<ChangeQuoteStatusForm> request = new HttpEntity<>(form);

        return restTemplate.postForObject(
                quoteServiceBaseUrl + "/api/quotes/" + quoteId + "/reject",
                request,
                QuoteViewDto.class
        );
    }
}