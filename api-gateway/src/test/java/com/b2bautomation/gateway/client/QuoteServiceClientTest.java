package com.b2bautomation.gateway.client;

import com.b2bautomation.gateway.dto.AddQuoteItemForm;
import com.b2bautomation.gateway.dto.ChangeQuoteStatusForm;
import com.b2bautomation.gateway.dto.CreateQuoteForm;
import com.b2bautomation.gateway.dto.QuoteViewDto;
import com.b2bautomation.gateway.dto.UpdateQuoteDiscountForm;
import com.b2bautomation.gateway.dto.UpdateQuoteHeaderForm;
import com.b2bautomation.gateway.dto.UpdateQuoteItemForm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.PATCH;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class QuoteServiceClientTest {

    private MockRestServiceServer server;
    private QuoteServiceClient client;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        server = MockRestServiceServer.createServer(restTemplate);
        client = new QuoteServiceClient(restTemplate, "http://quote-service");
    }

    @Test
    void getsAllQuotes() {
        server.expect(requestTo("http://quote-service/api/quotes"))
                .andExpect(method(GET))
                .andRespond(withSuccess("[{\"id\":1,\"quoteNumber\":\"Q-00001\"}]", MediaType.APPLICATION_JSON));

        List<QuoteViewDto> quotes = client.getAllQuotes();

        assertThat(quotes).hasSize(1);
        assertThat(quotes.get(0).getQuoteNumber()).isEqualTo("Q-00001");
        server.verify();
    }

    @Test
    void getsQuoteById() {
        server.expect(requestTo("http://quote-service/api/quotes/1"))
                .andExpect(method(GET))
                .andRespond(withSuccess("{\"id\":1,\"status\":\"DRAFT\"}", MediaType.APPLICATION_JSON));

        QuoteViewDto quote = client.getQuoteById(1L);

        assertThat(quote.getId()).isEqualTo(1L);
        assertThat(quote.getStatus()).isEqualTo("DRAFT");
        server.verify();
    }

    @Test
    void createsQuote() {
        server.expect(requestTo("http://quote-service/api/quotes"))
                .andExpect(method(POST))
                .andRespond(withSuccess("{\"id\":2,\"customerCompanyName\":\"Acme\"}", MediaType.APPLICATION_JSON));

        QuoteViewDto quote = client.createQuote(createQuoteForm());

        assertThat(quote.getId()).isEqualTo(2L);
        assertThat(quote.getCustomerCompanyName()).isEqualTo("Acme");
        server.verify();
    }

    @Test
    void updatesQuoteHeader() {
        server.expect(requestTo("http://quote-service/api/quotes/2"))
                .andExpect(method(PUT))
                .andRespond(withSuccess("{\"id\":2,\"customerCompanyName\":\"Acme Updated\"}", MediaType.APPLICATION_JSON));

        QuoteViewDto quote = client.updateQuoteHeader(2L, new UpdateQuoteHeaderForm());

        assertThat(quote.getCustomerCompanyName()).isEqualTo("Acme Updated");
        server.verify();
    }

    @Test
    void addsQuoteItem() {
        server.expect(requestTo("http://quote-service/api/quotes/2/items"))
                .andExpect(method(POST))
                .andRespond(withSuccess("{\"id\":2,\"subtotalAmount\":100.00}", MediaType.APPLICATION_JSON));

        QuoteViewDto quote = client.addItem(2L, addQuoteItemForm());

        assertThat(quote.getSubtotalAmount()).isEqualByComparingTo("100.00");
        server.verify();
    }

    @Test
    void updatesQuoteItem() {
        server.expect(requestTo("http://quote-service/api/quotes/2/items/5"))
                .andExpect(method(PUT))
                .andRespond(withSuccess("{\"id\":2,\"subtotalAmount\":200.00}", MediaType.APPLICATION_JSON));

        QuoteViewDto quote = client.updateItem(2L, 5L, updateQuoteItemForm());

        assertThat(quote.getSubtotalAmount()).isEqualByComparingTo("200.00");
        server.verify();
    }

    @Test
    void updatesQuoteDiscount() {
        server.expect(requestTo("http://quote-service/api/quotes/2/discount"))
                .andExpect(method(PATCH))
                .andRespond(withSuccess("{\"id\":2,\"totalAmount\":180.00}", MediaType.APPLICATION_JSON));

        QuoteViewDto quote = client.updateQuoteDiscount(2L, updateQuoteDiscountForm());

        assertThat(quote.getTotalAmount()).isEqualByComparingTo("180.00");
        server.verify();
    }

    @Test
    void removesQuoteItem() {
        server.expect(requestTo("http://quote-service/api/quotes/2/items/5"))
                .andExpect(method(DELETE))
                .andRespond(withSuccess("{\"id\":2}", MediaType.APPLICATION_JSON));

        client.removeItem(2L, 5L);

        server.verify();
    }

    @Test
    void submitsQuote() {
        server.expect(requestTo("http://quote-service/api/quotes/2/submit?changedBy=1"))
                .andExpect(method(POST))
                .andRespond(withSuccess("{\"id\":2,\"status\":\"SUBMITTED\"}", MediaType.APPLICATION_JSON));

        QuoteViewDto quote = client.submitQuote(2L, 1L);

        assertThat(quote.getStatus()).isEqualTo("SUBMITTED");
        server.verify();
    }

    @Test
    void approvesQuote() {
        server.expect(requestTo("http://quote-service/api/quotes/2/approve"))
                .andExpect(method(POST))
                .andRespond(withSuccess("{\"id\":2,\"status\":\"APPROVED\"}", MediaType.APPLICATION_JSON));

        QuoteViewDto quote = client.approveQuote(2L, statusForm());

        assertThat(quote.getStatus()).isEqualTo("APPROVED");
        server.verify();
    }

    @Test
    void rejectsQuote() {
        server.expect(requestTo("http://quote-service/api/quotes/2/reject"))
                .andExpect(method(POST))
                .andRespond(withSuccess("{\"id\":2,\"status\":\"REJECTED\"}", MediaType.APPLICATION_JSON));

        QuoteViewDto quote = client.rejectQuote(2L, statusForm());

        assertThat(quote.getStatus()).isEqualTo("REJECTED");
        server.verify();
    }

    private CreateQuoteForm createQuoteForm() {
        CreateQuoteForm form = new CreateQuoteForm();
        form.setCustomerCompanyName("Acme");
        form.setContactPerson("John Smith");
        form.setCreatedBy(1L);
        return form;
    }

    private AddQuoteItemForm addQuoteItemForm() {
        AddQuoteItemForm form = new AddQuoteItemForm();
        form.setProductId(10L);
        form.setQuantity(1);
        return form;
    }

    private UpdateQuoteItemForm updateQuoteItemForm() {
        UpdateQuoteItemForm form = new UpdateQuoteItemForm();
        form.setQuantity(2);
        return form;
    }

    private UpdateQuoteDiscountForm updateQuoteDiscountForm() {
        UpdateQuoteDiscountForm form = new UpdateQuoteDiscountForm();
        form.setDiscountType("PERCENT");
        form.setDiscountValue(new BigDecimal("10.00"));
        return form;
    }

    private ChangeQuoteStatusForm statusForm() {
        ChangeQuoteStatusForm form = new ChangeQuoteStatusForm();
        form.setChangedBy(1L);
        form.setComment("ok");
        return form;
    }
}
