package com.b2bautomation.order.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class QuoteServiceClient {

    private final RestTemplate restTemplate;
    private final String quoteServiceBaseUrl;

    public QuoteServiceClient(RestTemplate restTemplate,
                              @Value("${quote-service.base-url}") String quoteServiceBaseUrl) {
        this.restTemplate = restTemplate;
        this.quoteServiceBaseUrl = quoteServiceBaseUrl;
    }

    public QuoteClientResponse getQuoteById(Long quoteId) {
        String url = quoteServiceBaseUrl + "/api/quotes/" + quoteId;
        QuoteClientResponse response = restTemplate.getForObject(url, QuoteClientResponse.class);

        if (response == null) {
            throw new IllegalArgumentException("Quote not found in quote-service: " + quoteId);
        }

        return response;
    }
}