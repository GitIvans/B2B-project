package com.b2bautomation.gateway.client;

import com.b2bautomation.gateway.dto.CategoryViewDto;
import com.b2bautomation.gateway.dto.CreateCategoryForm;
import com.b2bautomation.gateway.dto.CreateProductForm;
import com.b2bautomation.gateway.dto.ProductViewDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
public class CatalogServiceClient {

    private final RestTemplate restTemplate;
    private final String catalogServiceBaseUrl;

    public CatalogServiceClient(RestTemplate restTemplate,
                                @Value("${catalog-service.base-url}") String catalogServiceBaseUrl) {
        this.restTemplate = restTemplate;
        this.catalogServiceBaseUrl = catalogServiceBaseUrl;
    }

    public List<CategoryViewDto> getAllCategories() {
        return restTemplate.exchange(
                catalogServiceBaseUrl + "/api/categories",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<CategoryViewDto>>() {}
        ).getBody();
    }

    public CategoryViewDto createCategory(CreateCategoryForm form) {
        HttpEntity<CreateCategoryForm> request = new HttpEntity<>(form);

        return restTemplate.postForObject(
                catalogServiceBaseUrl + "/api/categories",
                request,
                CategoryViewDto.class
        );
    }

    public List<ProductViewDto> getAllProducts() {
        return restTemplate.exchange(
                catalogServiceBaseUrl + "/api/products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ProductViewDto>>() {}
        ).getBody();
    }

    public List<ProductViewDto> getProductsByCategory(Long categoryId) {
        return restTemplate.exchange(
                catalogServiceBaseUrl + "/api/products?categoryId=" + categoryId,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ProductViewDto>>() {}
        ).getBody();
    }

    public ProductViewDto getProductById(Long id) {
        return restTemplate.getForObject(
                catalogServiceBaseUrl + "/api/products/" + id,
                ProductViewDto.class
        );
    }

    public ProductViewDto createProduct(CreateProductForm form) {
        HttpEntity<CreateProductForm> request = new HttpEntity<>(form);

        return restTemplate.postForObject(
                catalogServiceBaseUrl + "/api/products",
                request,
                ProductViewDto.class
        );
    }
}