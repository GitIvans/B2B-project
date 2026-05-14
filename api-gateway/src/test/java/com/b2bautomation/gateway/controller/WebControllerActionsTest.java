package com.b2bautomation.gateway.controller;

import com.b2bautomation.gateway.client.AuthServiceClient;
import com.b2bautomation.gateway.client.CatalogServiceClient;
import com.b2bautomation.gateway.client.NotificationServiceClient;
import com.b2bautomation.gateway.client.OrderServiceClient;
import com.b2bautomation.gateway.client.QuoteServiceClient;
import com.b2bautomation.gateway.dto.AddQuoteItemForm;
import com.b2bautomation.gateway.dto.AuditEventViewDto;
import com.b2bautomation.gateway.dto.CategoryViewDto;
import com.b2bautomation.gateway.dto.ChangeOrderStatusForm;
import com.b2bautomation.gateway.dto.ChangeQuoteStatusForm;
import com.b2bautomation.gateway.dto.CreateCategoryForm;
import com.b2bautomation.gateway.dto.CreateProductForm;
import com.b2bautomation.gateway.dto.OrderViewDto;
import com.b2bautomation.gateway.dto.ProductViewDto;
import com.b2bautomation.gateway.dto.QuoteViewDto;
import com.b2bautomation.gateway.dto.UpdateQuoteDiscountForm;
import com.b2bautomation.gateway.dto.UpdateQuoteHeaderForm;
import com.b2bautomation.gateway.dto.UpdateQuoteItemForm;
import com.b2bautomation.gateway.dto.UserViewDto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.ConcurrentModel;
import org.springframework.validation.BindingResult;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WebControllerActionsTest {

    private final QuoteServiceClient quoteServiceClient = mock(QuoteServiceClient.class);
    private final OrderServiceClient orderServiceClient = mock(OrderServiceClient.class);
    private final NotificationServiceClient notificationServiceClient = mock(NotificationServiceClient.class);
    private final CatalogServiceClient catalogServiceClient = mock(CatalogServiceClient.class);
    private final AuthServiceClient authServiceClient = mock(AuthServiceClient.class);

    private WebController controller;

    @BeforeEach
    void setUp() {
        controller = new WebController(
                quoteServiceClient,
                orderServiceClient,
                notificationServiceClient,
                catalogServiceClient,
                authServiceClient
        );
        authenticate("admin", "ROLE_ADMIN");
        when(authServiceClient.getUserByUsername("admin")).thenReturn(user(1L, "admin"));
        when(authServiceClient.getAllUsers()).thenReturn(List.of(user(1L, "admin")));
        when(catalogServiceClient.getAllProducts()).thenReturn(List.of(product(1L)));
        when(catalogServiceClient.getAllCategories()).thenReturn(List.of(category(1L)));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void updatesQuoteHeaderItemsDiscountAndStatuses() {
        QuoteViewDto quote = quote(10L, "DRAFT");
        when(quoteServiceClient.getQuoteById(10L)).thenReturn(quote);
        BindingResult ok = bindingResult(false);

        assertThat(controller.updateQuoteHeader(10L, new UpdateQuoteHeaderForm(), ok, new ConcurrentModel()))
                .isEqualTo("redirect:/quotes/10");
        assertThat(controller.addQuoteItem(10L, new AddQuoteItemForm(), ok, new ConcurrentModel()))
                .isEqualTo("redirect:/quotes/10");
        assertThat(controller.updateQuoteItem(10L, 5L, new UpdateQuoteItemForm(), ok, new ConcurrentModel()))
                .isEqualTo("redirect:/quotes/10");
        assertThat(controller.updateQuoteDiscount(10L, new UpdateQuoteDiscountForm(), ok, new ConcurrentModel()))
                .isEqualTo("redirect:/quotes/10");

        ChangeQuoteStatusForm statusForm = new ChangeQuoteStatusForm();
        assertThat(controller.approveQuote(10L, statusForm, ok, new ConcurrentModel()))
                .isEqualTo("redirect:/quotes/10");
        assertThat(statusForm.getChangedBy()).isEqualTo(1L);

        ChangeQuoteStatusForm rejectForm = new ChangeQuoteStatusForm();
        assertThat(controller.rejectQuote(10L, rejectForm, ok, new ConcurrentModel()))
                .isEqualTo("redirect:/quotes/10");
        assertThat(rejectForm.getChangedBy()).isEqualTo(1L);

        verify(quoteServiceClient).updateQuoteHeader(org.mockito.Mockito.eq(10L), org.mockito.Mockito.any());
        verify(quoteServiceClient).addItem(org.mockito.Mockito.eq(10L), org.mockito.Mockito.any());
        verify(quoteServiceClient).updateItem(org.mockito.Mockito.eq(10L), org.mockito.Mockito.eq(5L), org.mockito.Mockito.any());
        verify(quoteServiceClient).updateQuoteDiscount(org.mockito.Mockito.eq(10L), org.mockito.Mockito.any());
        verify(quoteServiceClient).approveQuote(org.mockito.Mockito.eq(10L), org.mockito.Mockito.any());
        verify(quoteServiceClient).rejectQuote(org.mockito.Mockito.eq(10L), org.mockito.Mockito.any());
    }

    @Test
    void returnsQuoteDetailsWhenQuoteFormsHaveValidationErrors() {
        QuoteViewDto quote = quote(10L, "DRAFT");
        when(quoteServiceClient.getQuoteById(10L)).thenReturn(quote);
        BindingResult errors = bindingResult(true);

        assertThat(controller.updateQuoteHeader(10L, new UpdateQuoteHeaderForm(), errors, new ConcurrentModel()))
                .isEqualTo("quote-details");
        assertThat(controller.addQuoteItem(10L, new AddQuoteItemForm(), errors, new ConcurrentModel()))
                .isEqualTo("quote-details");
        assertThat(controller.updateQuoteItem(10L, 5L, new UpdateQuoteItemForm(), errors, new ConcurrentModel()))
                .isEqualTo("quote-details");
        assertThat(controller.updateQuoteDiscount(10L, new UpdateQuoteDiscountForm(), errors, new ConcurrentModel()))
                .isEqualTo("quote-details");
        assertThat(controller.approveQuote(10L, new ChangeQuoteStatusForm(), errors, new ConcurrentModel()))
                .isEqualTo("quote-details");
        assertThat(controller.rejectQuote(10L, new ChangeQuoteStatusForm(), errors, new ConcurrentModel()))
                .isEqualTo("quote-details");
    }

    @Test
    void handlesOrderPagesAndStatusActions() {
        OrderViewDto order = order(20L, "CREATED");
        when(orderServiceClient.getAllOrders()).thenReturn(List.of(order));
        when(orderServiceClient.getOrderById(20L)).thenReturn(order);
        BindingResult ok = bindingResult(false);
        ConcurrentModel model = new ConcurrentModel();

        assertThat(controller.ordersPage(model)).isEqualTo("orders");
        assertThat((List<?>) model.getAttribute("orders")).hasSize(1);
        assertThat(controller.orderDetailsPage(20L, new ConcurrentModel())).isEqualTo("order-details");
        assertThat(controller.markOrderInProgress(20L, new ChangeOrderStatusForm(), ok, new ConcurrentModel()))
                .isEqualTo("redirect:/orders/20");
        assertThat(controller.completeOrder(20L, new ChangeOrderStatusForm(), ok, new ConcurrentModel()))
                .isEqualTo("redirect:/orders/20");
        assertThat(controller.cancelOrder(20L, new ChangeOrderStatusForm(), ok, new ConcurrentModel()))
                .isEqualTo("redirect:/orders/20");
    }

    @Test
    void returnsOrderDetailsWhenStatusFormsHaveValidationErrors() {
        OrderViewDto order = order(20L, "CREATED");
        when(orderServiceClient.getOrderById(20L)).thenReturn(order);
        BindingResult errors = bindingResult(true);

        assertThat(controller.markOrderInProgress(20L, new ChangeOrderStatusForm(), errors, new ConcurrentModel()))
                .isEqualTo("order-details");
        assertThat(controller.completeOrder(20L, new ChangeOrderStatusForm(), errors, new ConcurrentModel()))
                .isEqualTo("order-details");
        assertThat(controller.cancelOrder(20L, new ChangeOrderStatusForm(), errors, new ConcurrentModel()))
                .isEqualTo("order-details");
    }

    @Test
    void handlesProductsCategoriesAuditAndUsersPages() {
        ProductViewDto product = product(30L);
        CategoryViewDto category = category(40L);
        AuditEventViewDto auditEvent = new AuditEventViewDto();
        when(catalogServiceClient.getProductsByCategory(40L)).thenReturn(List.of(product));
        when(catalogServiceClient.getProductById(30L)).thenReturn(product);
        when(notificationServiceClient.getAuditEvents("QUOTE", 10L)).thenReturn(List.of(auditEvent));
        BindingResult ok = bindingResult(false);

        ConcurrentModel productsModel = new ConcurrentModel();
        assertThat(controller.productsPage(40L, productsModel)).isEqualTo("products");
        assertThat(productsModel.getAttribute("selectedCategoryId")).isEqualTo(40L);
        assertThat(controller.createCategory(new CreateCategoryForm(), ok, new ConcurrentModel()))
                .isEqualTo("redirect:/products");
        assertThat(controller.productDetailsPage(30L, new ConcurrentModel())).isEqualTo("product-details");
        assertThat(controller.auditEventsPage("QUOTE", 10L, new ConcurrentModel())).isEqualTo("audit-events");
        assertThat(controller.usersPage(new ConcurrentModel())).isEqualTo("users");
        verify(catalogServiceClient).createCategory(org.mockito.Mockito.any());
    }

    @Test
    void returnsProductsWhenProductOrCategoryFormsHaveValidationErrors() {
        BindingResult errors = bindingResult(true);

        assertThat(controller.createProduct(new CreateProductForm(), errors, new ConcurrentModel()))
                .isEqualTo("products");
        assertThat(controller.createCategory(new CreateCategoryForm(), errors, new ConcurrentModel()))
                .isEqualTo("products");
    }

    private BindingResult bindingResult(boolean hasErrors) {
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.hasErrors()).thenReturn(hasErrors);
        return bindingResult;
    }

    private void authenticate(String username, String role) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        username,
                        "n/a",
                        List.of(new SimpleGrantedAuthority(role))
                )
        );
    }

    private UserViewDto user(Long id, String username) {
        UserViewDto user = new UserViewDto();
        user.setId(id);
        user.setUsername(username);
        user.setFirstName(username);
        user.setLastName("User");
        return user;
    }

    private QuoteViewDto quote(Long id, String status) {
        QuoteViewDto quote = new QuoteViewDto();
        quote.setId(id);
        quote.setQuoteNumber("Q-0010");
        quote.setCustomerCompanyName("Acme");
        quote.setContactPerson("Anna");
        quote.setStatus(status);
        quote.setCreatedBy(1L);
        quote.setDiscountType("NONE");
        quote.setDiscountValue(BigDecimal.ZERO);
        return quote;
    }

    private OrderViewDto order(Long id, String status) {
        OrderViewDto order = new OrderViewDto();
        order.setId(id);
        order.setStatus(status);
        order.setCreatedBy(1L);
        return order;
    }

    private ProductViewDto product(Long id) {
        ProductViewDto product = new ProductViewDto();
        product.setId(id);
        product.setName("CRM");
        return product;
    }

    private CategoryViewDto category(Long id) {
        CategoryViewDto category = new CategoryViewDto();
        category.setId(id);
        category.setName("Services");
        return category;
    }
}
