package com.b2bautomation.gateway.controller;

import com.b2bautomation.gateway.client.AuthServiceClient;
import com.b2bautomation.gateway.client.CatalogServiceClient;
import com.b2bautomation.gateway.client.NotificationServiceClient;
import com.b2bautomation.gateway.client.OrderServiceClient;
import com.b2bautomation.gateway.client.QuoteServiceClient;
import com.b2bautomation.gateway.dto.CategoryViewDto;
import com.b2bautomation.gateway.dto.CreateProductForm;
import com.b2bautomation.gateway.dto.CreateQuoteForm;
import com.b2bautomation.gateway.dto.NotificationViewDto;
import com.b2bautomation.gateway.dto.OrderViewDto;
import com.b2bautomation.gateway.dto.ProductViewDto;
import com.b2bautomation.gateway.dto.QuoteItemViewDto;
import com.b2bautomation.gateway.dto.QuoteViewDto;
import com.b2bautomation.gateway.dto.RegisterUserForm;
import com.b2bautomation.gateway.dto.UserViewDto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.ConcurrentModel;
import org.springframework.validation.BindingResult;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WebControllerTest {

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
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void adminDashboardShowsAllCounters() {
        authenticate("admin", "ROLE_ADMIN");
        when(authServiceClient.getUserByUsername("admin")).thenReturn(user(1L, "admin"));
        when(quoteServiceClient.getAllQuotes()).thenReturn(List.of(quote(1L, "SUBMITTED"), quote(2L, "DRAFT")));
        when(orderServiceClient.getAllOrders()).thenReturn(List.of(order(1L)));
        when(notificationServiceClient.getAllNotifications()).thenReturn(List.of(notification("n1", 1L)));
        when(catalogServiceClient.getAllProducts()).thenReturn(List.of(product(1L)));
        when(authServiceClient.getAllUsers()).thenReturn(List.of(user(1L, "admin"), user(2L, "sales")));
        ConcurrentModel model = new ConcurrentModel();

        String view = controller.home(model);

        assertThat(view).isEqualTo("index");
        assertThat(model.getAttribute("quoteCount")).isEqualTo(2);
        assertThat(model.getAttribute("submittedQuoteCount")).isEqualTo(1L);
        assertThat(model.getAttribute("orderCount")).isEqualTo(1);
        assertThat(model.getAttribute("notificationCount")).isEqualTo(1);
        assertThat(model.getAttribute("productCount")).isEqualTo(1);
        assertThat(model.getAttribute("userCount")).isEqualTo(2);
        assertThat(model.getAttribute("dashboardMode")).isEqualTo("ADMIN");
    }

    @Test
    void salesDashboardUsesCurrentUserNotificationsAndToleratesBackendFailures() {
        authenticate("sales", "ROLE_SALES_MANAGER");
        when(authServiceClient.getUserByUsername("sales")).thenReturn(user(2L, "sales"));
        when(quoteServiceClient.getAllQuotes()).thenThrow(new ResourceAccessException("quote unavailable"));
        when(orderServiceClient.getAllOrders()).thenReturn(List.of(order(1L)));
        when(notificationServiceClient.getNotificationsByUserId(2L)).thenReturn(List.of(notification("n2", 2L)));
        when(catalogServiceClient.getAllProducts()).thenReturn(List.of(product(1L)));
        ConcurrentModel model = new ConcurrentModel();

        String view = controller.home(model);

        assertThat(view).isEqualTo("index");
        assertThat(model.getAttribute("quoteCount")).isEqualTo(0);
        assertThat(model.getAttribute("orderCount")).isEqualTo(1);
        assertThat(model.getAttribute("notificationCount")).isEqualTo(1);
        assertThat(model.getAttribute("userCount")).isEqualTo(0);
        assertThat(model.getAttribute("dashboardMode")).isEqualTo("SALES");
        verify(notificationServiceClient).getNotificationsByUserId(2L);
    }

    @Test
    void registrationPagePreparesForm() {
        ConcurrentModel model = new ConcurrentModel();

        String view = controller.registerPage(model);

        assertThat(view).isEqualTo("register");
        assertThat(model.getAttribute("registerUserForm")).isInstanceOf(RegisterUserForm.class);
    }

    @Test
    void registersUserAndRedirectsToLogin() {
        RegisterUserForm form = registerForm();
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.hasErrors()).thenReturn(false);

        String view = controller.registerUser(form, bindingResult, new ConcurrentModel());

        assertThat(view).isEqualTo("redirect:/login?registered");
        verify(authServiceClient).createUser(org.mockito.Mockito.argThat(request ->
                "new_sales".equals(request.getUsername())
                        && request.getRoles().contains("SALES_MANAGER")
                        && Boolean.TRUE.equals(request.getActive())
        ));
    }

    @Test
    void registrationRejectsPasswordMismatchAndAdminRole() {
        RegisterUserForm form = registerForm();
        form.setConfirmPassword("different-password");
        form.setRole("ADMIN");
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.hasErrors()).thenReturn(true);

        String view = controller.registerUser(form, bindingResult, new ConcurrentModel());

        assertThat(view).isEqualTo("register");
        verify(bindingResult).rejectValue("confirmPassword", "password.mismatch", "Passwords do not match");
        verify(bindingResult).rejectValue("role", "role.forbidden", "Admin role cannot be selected during registration");
    }

    @Test
    void quotesPageFiltersBySelectedStatusAndPreparesForms() {
        authenticate("sales", "ROLE_SALES_MANAGER");
        when(authServiceClient.getUserByUsername("sales")).thenReturn(user(2L, "sales"));
        when(quoteServiceClient.getAllQuotes()).thenReturn(List.of(quote(1L, "DRAFT"), quote(2L, "APPROVED")));
        when(catalogServiceClient.getAllProducts()).thenReturn(List.of(product(1L)));
        when(authServiceClient.getAllUsers()).thenReturn(List.of(user(2L, "sales")));
        ConcurrentModel model = new ConcurrentModel();

        String view = controller.quotesPage("APPROVED", model);

        assertThat(view).isEqualTo("quotes");
        assertThat((List<?>) model.getAttribute("quotes")).hasSize(1);
        assertThat(model.getAttribute("selectedStatus")).isEqualTo("APPROVED");
        CreateQuoteForm form = (CreateQuoteForm) model.getAttribute("createQuoteForm");
        assertThat(form.getCreatedBy()).isEqualTo(2L);
        assertThat(form.getItems()).hasSize(1);
    }

    @Test
    void quoteDetailsPagePreparesEditItemAndHeaderForms() {
        authenticate("sales", "ROLE_SALES_MANAGER");
        when(authServiceClient.getUserByUsername("sales")).thenReturn(user(2L, "sales"));
        QuoteViewDto quote = quote(1L, "DRAFT");
        quote.setItems(List.of(quoteItem(5L)));
        when(quoteServiceClient.getQuoteById(1L)).thenReturn(quote);
        when(catalogServiceClient.getAllProducts()).thenReturn(List.of(product(1L)));
        when(authServiceClient.getAllUsers()).thenReturn(List.of(user(2L, "sales")));
        ConcurrentModel model = new ConcurrentModel();

        String view = controller.quoteDetailsPage(1L, 5L, true, model);

        assertThat(view).isEqualTo("quote-details");
        assertThat(model.getAttribute("quote")).isSameAs(quote);
        assertThat(model.getAttribute("editingItemId")).isEqualTo(5L);
        assertThat(model.getAttribute("editHeader")).isEqualTo(true);
    }

    @Test
    void createQuoteReturnsFormWhenValidationFails() {
        authenticate("sales", "ROLE_SALES_MANAGER");
        when(authServiceClient.getUserByUsername("sales")).thenReturn(user(2L, "sales"));
        when(quoteServiceClient.getAllQuotes()).thenReturn(List.of());
        when(catalogServiceClient.getAllProducts()).thenReturn(List.of(product(1L)));
        when(authServiceClient.getAllUsers()).thenReturn(List.of(user(2L, "sales")));
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.hasErrors()).thenReturn(true);
        CreateQuoteForm form = new CreateQuoteForm();
        ConcurrentModel model = new ConcurrentModel();

        String view = controller.createQuote(form, bindingResult, model);

        assertThat(view).isEqualTo("quotes");
        assertThat(form.getCreatedBy()).isEqualTo(2L);
        assertThat(model.getAttribute("createQuoteForm")).isSameAs(form);
    }

    @Test
    void quoteActionsRedirectAfterSuccessfulCalls() {
        authenticate("sales", "ROLE_SALES_MANAGER");
        when(authServiceClient.getUserByUsername("sales")).thenReturn(user(2L, "sales"));
        OrderViewDto order = order(15L);
        when(orderServiceClient.createOrderFromQuote(1L)).thenReturn(order);

        assertThat(controller.removeQuoteItem(1L, 5L)).isEqualTo("redirect:/quotes/1");
        assertThat(controller.submitQuote(1L)).isEqualTo("redirect:/quotes/1");
        assertThat(controller.createOrderFromQuote(1L)).isEqualTo("redirect:/orders/15");
        verify(quoteServiceClient).removeItem(1L, 5L);
        verify(quoteServiceClient).submitQuote(1L, 2L);
    }

    @Test
    void notificationActionsRespectCurrentUserAndRedirect() {
        authenticate("sales", "ROLE_SALES_MANAGER");
        when(authServiceClient.getUserByUsername("sales")).thenReturn(user(2L, "sales"));
        when(notificationServiceClient.getNotificationsByUserId(2L)).thenReturn(List.of(notification("n2", 2L)));
        ConcurrentModel model = new ConcurrentModel();

        String view = controller.notificationsPage(null, model);
        String readRedirect = controller.markNotificationAsRead("n2", null);
        String deleteRedirect = controller.deleteNotification("n2", null);

        assertThat(view).isEqualTo("notifications");
        assertThat(model.getAttribute("selectedUserId")).isEqualTo(2L);
        assertThat(readRedirect).isEqualTo("redirect:/notifications");
        assertThat(deleteRedirect).isEqualTo("redirect:/notifications");
        verify(notificationServiceClient).markAsRead("n2");
        verify(notificationServiceClient).deleteNotification("n2");
    }

    @Test
    void productActionsPrepareCatalogDataAndNormalizeCurrency() {
        when(catalogServiceClient.getAllProducts()).thenReturn(List.of(product(1L)));
        when(catalogServiceClient.getAllCategories()).thenReturn(List.of(category(1L)));
        ConcurrentModel model = new ConcurrentModel();

        assertThat(controller.productsPage(null, model)).isEqualTo("products");
        assertThat((List<?>) model.getAttribute("products")).hasSize(1);

        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.hasErrors()).thenReturn(false);
        CreateProductForm form = new CreateProductForm();
        form.setCurrency(" eur ");

        assertThat(controller.createProduct(form, bindingResult, new ConcurrentModel())).isEqualTo("redirect:/products");
        assertThat(form.getCurrency()).isEqualTo("EUR");
        verify(catalogServiceClient).createProduct(form);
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
        user.setRoles(Set.of("SALES_MANAGER"));
        return user;
    }

    private RegisterUserForm registerForm() {
        RegisterUserForm form = new RegisterUserForm();
        form.setUsername("new_sales");
        form.setEmail("new_sales@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("password123");
        form.setFirstName("New");
        form.setLastName("Sales");
        form.setRole("SALES_MANAGER");
        return form;
    }

    private QuoteViewDto quote(Long id, String status) {
        QuoteViewDto quote = new QuoteViewDto();
        quote.setId(id);
        quote.setQuoteNumber("Q-0000" + id);
        quote.setCustomerCompanyName("Acme");
        quote.setContactPerson("John");
        quote.setStatus(status);
        quote.setDiscountType("NONE");
        quote.setDiscountValue(BigDecimal.ZERO);
        quote.setSubtotalAmount(BigDecimal.TEN);
        quote.setTotalAmount(BigDecimal.TEN);
        quote.setCreatedBy(2L);
        return quote;
    }

    private QuoteItemViewDto quoteItem(Long id) {
        QuoteItemViewDto item = new QuoteItemViewDto();
        item.setId(id);
        item.setQuantity(3);
        item.setDiscountType("PERCENT");
        item.setDiscountValue(BigDecimal.TEN);
        return item;
    }

    private OrderViewDto order(Long id) {
        OrderViewDto order = new OrderViewDto();
        order.setId(id);
        order.setCreatedBy(2L);
        order.setStatus("CREATED");
        return order;
    }

    private NotificationViewDto notification(String id, Long userId) {
        NotificationViewDto notification = new NotificationViewDto();
        notification.setId(id);
        notification.setUserId(userId);
        return notification;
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
