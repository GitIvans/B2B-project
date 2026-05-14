package com.b2bautomation.catalog.controller;

import com.b2bautomation.catalog.dto.CreateProductRequest;
import com.b2bautomation.catalog.dto.ProductResponse;
import com.b2bautomation.catalog.service.ProductService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductControllerTest {

    private final ProductService productService = mock(ProductService.class);
    private final ProductController controller = new ProductController(productService);

    @Test
    void createsProduct() {
        CreateProductRequest request = new CreateProductRequest();
        ProductResponse response = product(1L, "CRM-BASE");
        when(productService.createProduct(request)).thenReturn(response);

        ProductResponse result = controller.createProduct(request);

        assertThat(result).isSameAs(response);
        verify(productService).createProduct(request);
    }

    @Test
    void getsAllProductsWhenCategoryIsNotProvided() {
        when(productService.getAllProducts()).thenReturn(List.of(product(1L, "CRM-BASE")));

        List<ProductResponse> result = controller.getAllProducts(null);

        assertThat(result).hasSize(1);
        verify(productService).getAllProducts();
    }

    @Test
    void getsProductsByCategoryWhenCategoryIsProvided() {
        when(productService.getProductsByCategory(10L)).thenReturn(List.of(product(2L, "SETUP")));

        List<ProductResponse> result = controller.getAllProducts(10L);

        assertThat(result).hasSize(1);
        verify(productService).getProductsByCategory(10L);
    }

    @Test
    void getsProductById() {
        when(productService.getProductById(5L)).thenReturn(product(5L, "SUPPORT"));

        ProductResponse result = controller.getProductById(5L);

        assertThat(result.getId()).isEqualTo(5L);
        verify(productService).getProductById(5L);
    }

    private ProductResponse product(Long id, String sku) {
        return new ProductResponse(id, sku, sku, "Description", 10L, "Services", BigDecimal.TEN, "EUR", true, null, null);
    }
}
