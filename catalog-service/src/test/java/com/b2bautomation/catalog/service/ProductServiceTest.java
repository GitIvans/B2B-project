package com.b2bautomation.catalog.service;

import com.b2bautomation.catalog.dto.CreateProductRequest;
import com.b2bautomation.catalog.dto.ProductResponse;
import com.b2bautomation.catalog.entity.Category;
import com.b2bautomation.catalog.entity.Product;
import com.b2bautomation.catalog.repository.ProductRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProductServiceTest {

    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final CategoryService categoryService = mock(CategoryService.class);
    private final ProductService productService = new ProductService(productRepository, categoryService);

    @Test
    void createsProductWithNormalizedCurrencyAndDefaultActiveStatus() {
        CreateProductRequest request = productRequest();
        request.setCurrency("eur");
        request.setActive(null);

        when(productRepository.existsBySkuIgnoreCase("OFF-001")).thenReturn(false);
        when(categoryService.getCategoryEntityById(1L)).thenReturn(category());
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response = productService.createProduct(request);

        assertThat(response.getSku()).isEqualTo("OFF-001");
        assertThat(response.getCurrency()).isEqualTo("EUR");
        assertThat(response.getActive()).isTrue();
    }

    @Test
    void rejectsDuplicateSku() {
        CreateProductRequest request = productRequest();
        when(productRepository.existsBySkuIgnoreCase("OFF-001")).thenReturn(true);

        assertThatThrownBy(() -> productService.createProduct(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product with this SKU already exists");
    }

    private CreateProductRequest productRequest() {
        CreateProductRequest request = new CreateProductRequest();
        request.setSku("OFF-001");
        request.setName("Printer");
        request.setDescription("Office printer");
        request.setCategoryId(1L);
        request.setUnitPrice(new BigDecimal("249.99"));
        request.setCurrency("EUR");
        return request;
    }

    private Category category() {
        Category category = new Category();
        category.setName("Office Equipment");
        category.setDescription("Office products");
        category.setActive(true);
        return category;
    }
}
