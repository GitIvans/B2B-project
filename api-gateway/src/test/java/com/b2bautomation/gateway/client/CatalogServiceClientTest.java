package com.b2bautomation.gateway.client;

import com.b2bautomation.gateway.dto.CategoryViewDto;
import com.b2bautomation.gateway.dto.CreateCategoryForm;
import com.b2bautomation.gateway.dto.CreateProductForm;
import com.b2bautomation.gateway.dto.ProductViewDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class CatalogServiceClientTest {

    private MockRestServiceServer server;
    private CatalogServiceClient client;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        server = MockRestServiceServer.createServer(restTemplate);
        client = new CatalogServiceClient(restTemplate, "http://catalog-service");
    }

    @Test
    void getsAllCategories() {
        server.expect(requestTo("http://catalog-service/api/categories"))
                .andExpect(method(GET))
                .andRespond(withSuccess("[{\"id\":1,\"name\":\"Software\"}]", MediaType.APPLICATION_JSON));

        List<CategoryViewDto> categories = client.getAllCategories();

        assertThat(categories).hasSize(1);
        assertThat(categories.get(0).getName()).isEqualTo("Software");
        server.verify();
    }

    @Test
    void createsCategory() {
        CreateCategoryForm form = new CreateCategoryForm();
        form.setName("Services");

        server.expect(requestTo("http://catalog-service/api/categories"))
                .andExpect(method(POST))
                .andRespond(withSuccess("{\"id\":2,\"name\":\"Services\"}", MediaType.APPLICATION_JSON));

        CategoryViewDto category = client.createCategory(form);

        assertThat(category.getId()).isEqualTo(2L);
        assertThat(category.getName()).isEqualTo("Services");
        server.verify();
    }

    @Test
    void getsAllProducts() {
        server.expect(requestTo("http://catalog-service/api/products"))
                .andExpect(method(GET))
                .andRespond(withSuccess("[{\"id\":10,\"sku\":\"CRM-BASE\",\"name\":\"CRM Base\"}]", MediaType.APPLICATION_JSON));

        List<ProductViewDto> products = client.getAllProducts();

        assertThat(products).hasSize(1);
        assertThat(products.get(0).getSku()).isEqualTo("CRM-BASE");
        server.verify();
    }

    @Test
    void getsProductsByCategory() {
        server.expect(requestTo("http://catalog-service/api/products?categoryId=1"))
                .andExpect(method(GET))
                .andRespond(withSuccess("[{\"id\":11,\"categoryId\":1,\"name\":\"Setup\"}]", MediaType.APPLICATION_JSON));

        List<ProductViewDto> products = client.getProductsByCategory(1L);

        assertThat(products).hasSize(1);
        assertThat(products.get(0).getCategoryId()).isEqualTo(1L);
        server.verify();
    }

    @Test
    void getsProductById() {
        server.expect(requestTo("http://catalog-service/api/products/10"))
                .andExpect(method(GET))
                .andRespond(withSuccess("{\"id\":10,\"sku\":\"CRM-BASE\",\"name\":\"CRM Base\"}", MediaType.APPLICATION_JSON));

        ProductViewDto product = client.getProductById(10L);

        assertThat(product.getId()).isEqualTo(10L);
        assertThat(product.getName()).isEqualTo("CRM Base");
        server.verify();
    }

    @Test
    void createsProduct() {
        CreateProductForm form = new CreateProductForm();
        form.setSku("CRM-PRO");
        form.setName("CRM Pro");
        form.setCategoryId(1L);
        form.setUnitPrice(new BigDecimal("199.00"));
        form.setCurrency("EUR");

        server.expect(requestTo("http://catalog-service/api/products"))
                .andExpect(method(POST))
                .andRespond(withSuccess("{\"id\":12,\"sku\":\"CRM-PRO\",\"name\":\"CRM Pro\"}", MediaType.APPLICATION_JSON));

        ProductViewDto product = client.createProduct(form);

        assertThat(product.getId()).isEqualTo(12L);
        assertThat(product.getSku()).isEqualTo("CRM-PRO");
        server.verify();
    }
}
