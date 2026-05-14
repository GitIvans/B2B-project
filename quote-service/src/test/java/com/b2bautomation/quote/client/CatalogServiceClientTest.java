package com.b2bautomation.quote.client;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class CatalogServiceClientTest {

    @Test
    void getsProductById() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        CatalogServiceClient client = new CatalogServiceClient(restTemplate, "http://catalog-service");

        server.expect(requestTo("http://catalog-service/api/products/10"))
                .andExpect(method(GET))
                .andRespond(withSuccess("{\"id\":10,\"sku\":\"CRM-BASE\",\"name\":\"CRM Base\"}", MediaType.APPLICATION_JSON));

        CatalogProductResponse product = client.getProductById(10L);

        assertThat(product.getId()).isEqualTo(10L);
        assertThat(product.getSku()).isEqualTo("CRM-BASE");
        server.verify();
    }

    @Test
    void rejectsMissingProductResponse() {
        RestTemplate restTemplate = mock(RestTemplate.class);
        CatalogServiceClient client = new CatalogServiceClient(restTemplate, "http://catalog-service");
        when(restTemplate.getForObject("http://catalog-service/api/products/99", CatalogProductResponse.class)).thenReturn(null);

        assertThatThrownBy(() -> client.getProductById(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product not found");
    }
}
