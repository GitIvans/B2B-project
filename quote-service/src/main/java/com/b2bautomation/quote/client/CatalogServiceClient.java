package com.b2bautomation.quote.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class CatalogServiceClient {

    private final RestTemplate restTemplate;
    private final String catalogServiceBaseUrl;

    public CatalogServiceClient(RestTemplate restTemplate,
                                @Value("${catalog-service.base-url}") String catalogServiceBaseUrl) {
        this.restTemplate = restTemplate;
        this.catalogServiceBaseUrl = catalogServiceBaseUrl;
    }

    public CatalogProductResponse getProductById(Long productId) {
        String url = catalogServiceBaseUrl + "/api/products/" + productId;
        CatalogProductResponse response = restTemplate.getForObject(url, CatalogProductResponse.class);

        if (response == null) {
            throw new IllegalArgumentException("Product not found in catalog-service: " + productId);
        }

        return response;
    }
}