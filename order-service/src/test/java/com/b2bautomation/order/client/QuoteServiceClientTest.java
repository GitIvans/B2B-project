package com.b2bautomation.order.client;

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

class QuoteServiceClientTest {

    @Test
    void getsQuoteById() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        QuoteServiceClient client = new QuoteServiceClient(restTemplate, "http://quote-service");

        server.expect(requestTo("http://quote-service/api/quotes/10"))
                .andExpect(method(GET))
                .andRespond(withSuccess("{\"id\":10,\"quoteNumber\":\"Q-00010\",\"status\":\"APPROVED\"}", MediaType.APPLICATION_JSON));

        QuoteClientResponse quote = client.getQuoteById(10L);

        assertThat(quote.getId()).isEqualTo(10L);
        assertThat(quote.getStatus()).isEqualTo("APPROVED");
        server.verify();
    }

    @Test
    void rejectsMissingQuoteResponse() {
        RestTemplate restTemplate = mock(RestTemplate.class);
        QuoteServiceClient client = new QuoteServiceClient(restTemplate, "http://quote-service");
        when(restTemplate.getForObject("http://quote-service/api/quotes/99", QuoteClientResponse.class)).thenReturn(null);

        assertThatThrownBy(() -> client.getQuoteById(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Quote not found");
    }
}
