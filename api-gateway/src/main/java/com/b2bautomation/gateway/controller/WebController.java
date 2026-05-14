package com.b2bautomation.gateway.controller;

import com.b2bautomation.gateway.client.AuthServiceClient;
import com.b2bautomation.gateway.client.CatalogServiceClient;
import com.b2bautomation.gateway.client.NotificationServiceClient;
import com.b2bautomation.gateway.client.OrderServiceClient;
import com.b2bautomation.gateway.client.QuoteServiceClient;
import com.b2bautomation.gateway.dto.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.client.RestClientException;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Controller
public class WebController {

    private final QuoteServiceClient quoteServiceClient;
    private final OrderServiceClient orderServiceClient;
    private final NotificationServiceClient notificationServiceClient;
    private final CatalogServiceClient catalogServiceClient;
    private final AuthServiceClient authServiceClient;

    public WebController(QuoteServiceClient quoteServiceClient,
                         OrderServiceClient orderServiceClient,
                         NotificationServiceClient notificationServiceClient,
                         CatalogServiceClient catalogServiceClient,
                         AuthServiceClient authServiceClient) {
        this.quoteServiceClient = quoteServiceClient;
        this.orderServiceClient = orderServiceClient;
        this.notificationServiceClient = notificationServiceClient;
        this.catalogServiceClient = catalogServiceClient;
        this.authServiceClient = authServiceClient;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerUserForm", new RegisterUserForm());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("registerUserForm") RegisterUserForm form,
                               BindingResult bindingResult,
                               Model model) {
        if (!Objects.equals(form.getPassword(), form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match");
        }

        if ("ADMIN".equalsIgnoreCase(form.getRole())) {
            bindingResult.rejectValue("role", "role.forbidden", "Admin role cannot be selected during registration");
        }

        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            authServiceClient.createUser(buildCreateUserRequest(form));
            return "redirect:/login?registered";
        } catch (Exception ex) {
            model.addAttribute("registrationError", "Registration failed. Username or email may already exist.");
            return "register";
        }
    }

    @GetMapping("/")
    public String home(Model model) {
        boolean admin = hasRole("ROLE_ADMIN");
        boolean sales = hasRole("ROLE_SALES_MANAGER");
        boolean approver = hasRole("ROLE_APPROVER");
        UserViewDto currentUser = currentUser();

        List<QuoteViewDto> quotes = safeList(quoteServiceClient::getAllQuotes);
        List<OrderViewDto> orders = (admin || sales) ? safeList(orderServiceClient::getAllOrders) : Collections.emptyList();
        List<NotificationViewDto> notifications = admin
                ? safeList(notificationServiceClient::getAllNotifications)
                : safeList(() -> notificationServiceClient.getNotificationsByUserId(currentUser.getId()));
        List<ProductViewDto> products = safeList(catalogServiceClient::getAllProducts);
        List<UserViewDto> users = admin ? safeList(authServiceClient::getAllUsers) : Collections.emptyList();

        model.addAttribute("quoteCount", quotes != null ? quotes.size() : 0);
        model.addAttribute("submittedQuoteCount", quotes != null ? quotes.stream().filter(quote -> "SUBMITTED".equals(String.valueOf(quote.getStatus()))).count() : 0);
        model.addAttribute("orderCount", orders != null ? orders.size() : 0);
        model.addAttribute("notificationCount", notifications != null ? notifications.size() : 0);
        model.addAttribute("productCount", products != null ? products.size() : 0);
        model.addAttribute("userCount", users != null ? users.size() : 0);
        model.addAttribute("dashboardMode", admin ? "ADMIN" : approver ? "APPROVER" : "SALES");

        return "index";
    }

    private CreateUserRequest buildCreateUserRequest(RegisterUserForm form) {
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername(form.getUsername());
        request.setEmail(form.getEmail());
        request.setPassword(form.getPassword());
        request.setFirstName(form.getFirstName());
        request.setLastName(form.getLastName());
        request.setActive(true);
        request.setRoles(Set.of(form.getRole()));
        return request;
    }

    @GetMapping("/quotes")
    public String quotesPage(@RequestParam(name = "status", required = false) String status,
                             Model model) {
        loadQuotesPageData(model, new CreateQuoteForm(), status);
        return "quotes";
    }

    @PostMapping("/quotes")
    public String createQuote(@Valid @ModelAttribute("createQuoteForm") CreateQuoteForm form,
                              BindingResult bindingResult,
                              Model model) {
        form.setCreatedBy(currentUserId());

        if (bindingResult.hasErrors()) {
            loadQuotesPageData(model, form, null);
            return "quotes";
        }

        try {
            quoteServiceClient.createQuote(form);
            return "redirect:/quotes";
        } catch (Exception ex) {
            model.addAttribute("quoteCreateError", "Failed to create quote. Please check the entered data.");
            loadQuotesPageData(model, form, null);
            return "quotes";
        }
    }

    @GetMapping("/quotes/{id}")
    public String quoteDetailsPage(@PathVariable("id") Long id,
                                   @RequestParam(name = "editItemId", required = false) Long editItemId,
                                   @RequestParam(name = "editHeader", required = false, defaultValue = "false") boolean editHeader,
                                   Model model) {
        QuoteViewDto quote = quoteServiceClient.getQuoteById(id);

        UpdateQuoteItemForm updateItemForm = new UpdateQuoteItemForm();
        if (editItemId != null && quote.getItems() != null) {
            quote.getItems().stream()
                    .filter(item -> item.getId().equals(editItemId))
                    .findFirst()
                    .ifPresent(item -> {
                        updateItemForm.setQuantity(item.getQuantity());
                        updateItemForm.setDiscountType(item.getDiscountType());
                        updateItemForm.setDiscountValue(item.getDiscountValue());
                    });
        }

        UpdateQuoteHeaderForm updateHeaderForm = buildHeaderFormFromQuote(quote);

        loadQuoteDetailsPageData(
                model,
                quote,
                new AddQuoteItemForm(),
                buildDiscountFormFromQuote(quote),
                new ChangeQuoteStatusForm(),
                updateItemForm,
                editItemId,
                updateHeaderForm,
                editHeader
        );
        return "quote-details";
    }

    @PostMapping("/quotes/{id}/header")
    public String updateQuoteHeader(@PathVariable("id") Long id,
                                    @Valid @ModelAttribute("updateQuoteHeaderForm") UpdateQuoteHeaderForm form,
                                    BindingResult bindingResult,
                                    Model model) {
        QuoteViewDto quote = quoteServiceClient.getQuoteById(id);

        if (bindingResult.hasErrors()) {
            loadQuoteDetailsPageData(
                    model,
                    quote,
                    new AddQuoteItemForm(),
                    buildDiscountFormFromQuote(quote),
                    new ChangeQuoteStatusForm(),
                    new UpdateQuoteItemForm(),
                    null,
                    form,
                    true
            );
            return "quote-details";
        }

        try {
            quoteServiceClient.updateQuoteHeader(id, form);
            return "redirect:/quotes/" + id;
        } catch (Exception ex) {
            model.addAttribute("quoteHeaderError", "Failed to update quote header.");
            loadQuoteDetailsPageData(
                    model,
                    quote,
                    new AddQuoteItemForm(),
                    buildDiscountFormFromQuote(quote),
                    new ChangeQuoteStatusForm(),
                    new UpdateQuoteItemForm(),
                    null,
                    form,
                    true
            );
            return "quote-details";
        }
    }

    @PostMapping("/quotes/{id}/items")
    public String addQuoteItem(@PathVariable("id") Long id,
                               @Valid @ModelAttribute("addQuoteItemForm") AddQuoteItemForm form,
                               BindingResult bindingResult,
                               Model model) {
        QuoteViewDto quote = quoteServiceClient.getQuoteById(id);

        if (bindingResult.hasErrors()) {
            loadQuoteDetailsPageData(
                    model,
                    quote,
                    form,
                    buildDiscountFormFromQuote(quote),
                    new ChangeQuoteStatusForm(),
                    new UpdateQuoteItemForm(),
                    null,
                    buildHeaderFormFromQuote(quote),
                    false
            );
            return "quote-details";
        }

        try {
            quoteServiceClient.addItem(id, form);
            return "redirect:/quotes/" + id;
        } catch (Exception ex) {
            model.addAttribute("quoteItemError", "Failed to add item to quote.");
            loadQuoteDetailsPageData(
                    model,
                    quote,
                    form,
                    buildDiscountFormFromQuote(quote),
                    new ChangeQuoteStatusForm(),
                    new UpdateQuoteItemForm(),
                    null,
                    buildHeaderFormFromQuote(quote),
                    false
            );
            return "quote-details";
        }
    }

    @PostMapping("/quotes/{quoteId}/items/{itemId}/update")
    public String updateQuoteItem(@PathVariable("quoteId") Long quoteId,
                                  @PathVariable("itemId") Long itemId,
                                  @Valid @ModelAttribute("updateQuoteItemForm") UpdateQuoteItemForm form,
                                  BindingResult bindingResult,
                                  Model model) {
        QuoteViewDto quote = quoteServiceClient.getQuoteById(quoteId);

        if (bindingResult.hasErrors()) {
            loadQuoteDetailsPageData(
                    model,
                    quote,
                    new AddQuoteItemForm(),
                    buildDiscountFormFromQuote(quote),
                    new ChangeQuoteStatusForm(),
                    form,
                    itemId,
                    buildHeaderFormFromQuote(quote),
                    false
            );
            return "quote-details";
        }

        try {
            quoteServiceClient.updateItem(quoteId, itemId, form);
            return "redirect:/quotes/" + quoteId;
        } catch (Exception ex) {
            model.addAttribute("quoteItemUpdateError", "Failed to update item.");
            loadQuoteDetailsPageData(
                    model,
                    quote,
                    new AddQuoteItemForm(),
                    buildDiscountFormFromQuote(quote),
                    new ChangeQuoteStatusForm(),
                    form,
                    itemId,
                    buildHeaderFormFromQuote(quote),
                    false
            );
            return "quote-details";
        }
    }

    @PostMapping("/quotes/{id}/discount")
    public String updateQuoteDiscount(@PathVariable("id") Long id,
                                      @Valid @ModelAttribute("updateQuoteDiscountForm") UpdateQuoteDiscountForm form,
                                      BindingResult bindingResult,
                                      Model model) {
        QuoteViewDto quote = quoteServiceClient.getQuoteById(id);

        if (bindingResult.hasErrors()) {
            loadQuoteDetailsPageData(
                    model,
                    quote,
                    new AddQuoteItemForm(),
                    form,
                    new ChangeQuoteStatusForm(),
                    new UpdateQuoteItemForm(),
                    null,
                    buildHeaderFormFromQuote(quote),
                    false
            );
            return "quote-details";
        }

        try {
            quoteServiceClient.updateQuoteDiscount(id, form);
            return "redirect:/quotes/" + id;
        } catch (Exception ex) {
            model.addAttribute("quoteDiscountError", "Failed to update quote discount.");
            loadQuoteDetailsPageData(
                    model,
                    quote,
                    new AddQuoteItemForm(),
                    form,
                    new ChangeQuoteStatusForm(),
                    new UpdateQuoteItemForm(),
                    null,
                    buildHeaderFormFromQuote(quote),
                    false
            );
            return "quote-details";
        }
    }

    @PostMapping("/quotes/{quoteId}/items/{itemId}/delete")
    public String removeQuoteItem(@PathVariable("quoteId") Long quoteId,
                                  @PathVariable("itemId") Long itemId) {
        quoteServiceClient.removeItem(quoteId, itemId);
        return "redirect:/quotes/" + quoteId;
    }

    @PostMapping("/quotes/{id}/submit")
    public String submitQuote(@PathVariable("id") Long id) {
        quoteServiceClient.submitQuote(id, currentUserId());
        return "redirect:/quotes/" + id;
    }

    @PostMapping("/quotes/{id}/approve")
    public String approveQuote(@PathVariable("id") Long id,
                               @Valid @ModelAttribute("changeQuoteStatusForm") ChangeQuoteStatusForm form,
                               BindingResult bindingResult,
                               Model model) {
        form.setChangedBy(currentUserId());
        QuoteViewDto quote = quoteServiceClient.getQuoteById(id);

        if (bindingResult.hasErrors()) {
            loadQuoteDetailsPageData(
                    model,
                    quote,
                    new AddQuoteItemForm(),
                    buildDiscountFormFromQuote(quote),
                    form,
                    new UpdateQuoteItemForm(),
                    null,
                    buildHeaderFormFromQuote(quote),
                    false
            );
            return "quote-details";
        }

        try {
            quoteServiceClient.approveQuote(id, form);
            return "redirect:/quotes/" + id;
        } catch (Exception ex) {
            model.addAttribute("quoteStatusError", "Failed to approve quote.");
            loadQuoteDetailsPageData(
                    model,
                    quote,
                    new AddQuoteItemForm(),
                    buildDiscountFormFromQuote(quote),
                    form,
                    new UpdateQuoteItemForm(),
                    null,
                    buildHeaderFormFromQuote(quote),
                    false
            );
            return "quote-details";
        }
    }

    @PostMapping("/quotes/{id}/reject")
    public String rejectQuote(@PathVariable("id") Long id,
                              @Valid @ModelAttribute("changeQuoteStatusForm") ChangeQuoteStatusForm form,
                              BindingResult bindingResult,
                              Model model) {
        form.setChangedBy(currentUserId());
        QuoteViewDto quote = quoteServiceClient.getQuoteById(id);

        if (bindingResult.hasErrors()) {
            loadQuoteDetailsPageData(
                    model,
                    quote,
                    new AddQuoteItemForm(),
                    buildDiscountFormFromQuote(quote),
                    form,
                    new UpdateQuoteItemForm(),
                    null,
                    buildHeaderFormFromQuote(quote),
                    false
            );
            return "quote-details";
        }

        try {
            quoteServiceClient.rejectQuote(id, form);
            return "redirect:/quotes/" + id;
        } catch (Exception ex) {
            model.addAttribute("quoteStatusError", "Failed to reject quote.");
            loadQuoteDetailsPageData(
                    model,
                    quote,
                    new AddQuoteItemForm(),
                    buildDiscountFormFromQuote(quote),
                    form,
                    new UpdateQuoteItemForm(),
                    null,
                    buildHeaderFormFromQuote(quote),
                    false
            );
            return "quote-details";
        }
    }

    @PostMapping("/quotes/{id}/create-order")
    public String createOrderFromQuote(@PathVariable("id") Long id) {
        OrderViewDto order = orderServiceClient.createOrderFromQuote(id);
        return "redirect:/orders/" + order.getId();
    }

    @GetMapping("/orders")
    public String ordersPage(Model model) {
        List<OrderViewDto> orders = orderServiceClient.getAllOrders();
        model.addAttribute("orders", orders);
        return "orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetailsPage(@PathVariable("id") Long id, Model model) {
        OrderViewDto order = orderServiceClient.getOrderById(id);
        loadOrderDetailsPageData(model, order, new ChangeOrderStatusForm());
        return "order-details";
    }

    @PostMapping("/orders/{id}/in-progress")
    public String markOrderInProgress(@PathVariable("id") Long id,
                                      @Valid @ModelAttribute("changeOrderStatusForm") ChangeOrderStatusForm form,
                                      BindingResult bindingResult,
                                      Model model) {
        form.setChangedBy(currentUserId());
        OrderViewDto order = orderServiceClient.getOrderById(id);

        if (bindingResult.hasErrors()) {
            loadOrderDetailsPageData(model, order, form);
            return "order-details";
        }

        try {
            orderServiceClient.markInProgress(id, form);
            return "redirect:/orders/" + id;
        } catch (Exception ex) {
            model.addAttribute("orderStatusError", "Failed to move order to IN_PROGRESS.");
            loadOrderDetailsPageData(model, order, form);
            return "order-details";
        }
    }

    @PostMapping("/orders/{id}/complete")
    public String completeOrder(@PathVariable("id") Long id,
                                @Valid @ModelAttribute("changeOrderStatusForm") ChangeOrderStatusForm form,
                                BindingResult bindingResult,
                                Model model) {
        form.setChangedBy(currentUserId());
        OrderViewDto order = orderServiceClient.getOrderById(id);

        if (bindingResult.hasErrors()) {
            loadOrderDetailsPageData(model, order, form);
            return "order-details";
        }

        try {
            orderServiceClient.completeOrder(id, form);
            return "redirect:/orders/" + id;
        } catch (Exception ex) {
            model.addAttribute("orderStatusError", "Failed to complete order.");
            loadOrderDetailsPageData(model, order, form);
            return "order-details";
        }
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancelOrder(@PathVariable("id") Long id,
                              @Valid @ModelAttribute("changeOrderStatusForm") ChangeOrderStatusForm form,
                              BindingResult bindingResult,
                              Model model) {
        form.setChangedBy(currentUserId());
        OrderViewDto order = orderServiceClient.getOrderById(id);

        if (bindingResult.hasErrors()) {
            loadOrderDetailsPageData(model, order, form);
            return "order-details";
        }

        try {
            orderServiceClient.cancelOrder(id, form);
            return "redirect:/orders/" + id;
        } catch (Exception ex) {
            model.addAttribute("orderStatusError", "Failed to cancel order.");
            loadOrderDetailsPageData(model, order, form);
            return "order-details";
        }
    }

    @GetMapping("/notifications")
    public String notificationsPage(@RequestParam(name = "userId", required = false) Long userId,
                                    Model model) {
        UserViewDto currentUser = currentUser();
        boolean admin = hasRole("ROLE_ADMIN");
        Long effectiveUserId = admin ? userId : currentUser.getId();

        List<NotificationViewDto> notifications =
                effectiveUserId != null
                        ? notificationServiceClient.getNotificationsByUserId(effectiveUserId)
                        : notificationServiceClient.getAllNotifications();

        model.addAttribute("notifications", notifications);
        model.addAttribute("selectedUserId", effectiveUserId);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("adminNotificationsView", admin);
        return "notifications";
    }

    @PostMapping("/notifications/{id}/read")
    public String markNotificationAsRead(@PathVariable("id") String id,
                                         @RequestParam(name = "userId", required = false) Long userId) {
        ensureNotificationAccess(id);
        notificationServiceClient.markAsRead(id);

        if (userId != null) {
            return "redirect:/notifications?userId=" + userId;
        }
        return "redirect:/notifications";
    }

    @PostMapping("/notifications/{id}/delete")
    public String deleteNotification(@PathVariable("id") String id,
                                     @RequestParam(name = "userId", required = false) Long userId) {
        ensureNotificationAccess(id);
        notificationServiceClient.deleteNotification(id);

        if (hasRole("ROLE_ADMIN") && userId != null) {
            return "redirect:/notifications?userId=" + userId;
        }
        return "redirect:/notifications";
    }

    private void ensureNotificationAccess(String notificationId) {
        if (hasRole("ROLE_ADMIN")) {
            return;
        }

        Long currentUserId = currentUserId();
        boolean belongsToCurrentUser = notificationServiceClient.getNotificationsByUserId(currentUserId)
                .stream()
                .anyMatch(notification -> notification.getId().equals(notificationId));

        if (!belongsToCurrentUser) {
            throw new IllegalArgumentException("Notification does not belong to current user");
        }
    }

    @GetMapping("/audit-events")
    public String auditEventsPage(@RequestParam(name = "entityType") String entityType,
                                  @RequestParam(name = "entityId") Long entityId,
                                  Model model) {
        List<AuditEventViewDto> auditEvents =
                notificationServiceClient.getAuditEvents(entityType, entityId);

        model.addAttribute("auditEvents", auditEvents);
        model.addAttribute("entityType", entityType);
        model.addAttribute("entityId", entityId);

        return "audit-events";
    }

    @GetMapping("/products")
    public String productsPage(@RequestParam(name = "categoryId", required = false) Long categoryId,
                               Model model) {
        loadProductsPageData(model, categoryId, new CreateProductForm(), new CreateCategoryForm());
        return "products";
    }

    @PostMapping("/products")
    public String createProduct(@Valid @ModelAttribute("createProductForm") CreateProductForm form,
                                BindingResult bindingResult,
                                Model model) {
        if (bindingResult.hasErrors()) {
            loadProductsPageData(model, null, form, new CreateCategoryForm());
            return "products";
        }

        try {
            form.setCurrency(form.getCurrency() != null ? form.getCurrency().trim().toUpperCase() : null);
            catalogServiceClient.createProduct(form);
            return "redirect:/products";
        } catch (Exception ex) {
            model.addAttribute("productCreateError", "Failed to create product. Please check the entered data.");
            loadProductsPageData(model, null, form, new CreateCategoryForm());
            return "products";
        }
    }

    @PostMapping("/categories")
    public String createCategory(@Valid @ModelAttribute("createCategoryForm") CreateCategoryForm form,
                                 BindingResult bindingResult,
                                 Model model) {
        if (bindingResult.hasErrors()) {
            loadProductsPageData(model, null, new CreateProductForm(), form);
            return "products";
        }

        try {
            catalogServiceClient.createCategory(form);
            return "redirect:/products";
        } catch (Exception ex) {
            model.addAttribute("categoryCreateError", "Failed to create category. Please check the entered data.");
            loadProductsPageData(model, null, new CreateProductForm(), form);
            return "products";
        }
    }

    @GetMapping("/products/{id}")
    public String productDetailsPage(@PathVariable("id") Long id, Model model) {
        ProductViewDto product = catalogServiceClient.getProductById(id);
        model.addAttribute("product", product);
        return "product-details";
    }

    @GetMapping("/users")
    public String usersPage(Model model) {
        List<UserViewDto> users = authServiceClient.getAllUsers();
        model.addAttribute("users", users);
        return "users";
    }

    private void loadProductsPageData(Model model,
                                      Long categoryId,
                                      CreateProductForm productForm,
                                      CreateCategoryForm categoryForm) {
        List<ProductViewDto> products =
                categoryId != null
                        ? catalogServiceClient.getProductsByCategory(categoryId)
                        : catalogServiceClient.getAllProducts();

        List<CategoryViewDto> categories = catalogServiceClient.getAllCategories();

        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("createProductForm", productForm);
        model.addAttribute("createCategoryForm", categoryForm);
    }

    private void loadQuotesPageData(Model model, CreateQuoteForm form, String selectedStatus) {
        List<QuoteViewDto> allQuotes = quoteServiceClient.getAllQuotes();
        List<QuoteViewDto> quotes = filterQuotesByStatus(allQuotes, selectedStatus);
        List<ProductViewDto> products = catalogServiceClient.getAllProducts();
        List<UserViewDto> users = authServiceClient.getAllUsers();
        UserViewDto currentUser = currentUser();
        Map<Long, String> userNames = userNameMap(users);

        if (form.getItems() == null || form.getItems().isEmpty()) {
            CreateQuoteItemForm firstItem = new CreateQuoteItemForm();
            firstItem.setQuantity(1);
            form.setItems(new java.util.ArrayList<>(List.of(firstItem)));
        }

        form.setCreatedBy(currentUser.getId());

        model.addAttribute("quotes", quotes);
        model.addAttribute("products", products);
        model.addAttribute("users", users);
        model.addAttribute("userNames", userNames);
        model.addAttribute("selectedStatus", selectedStatus);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("createQuoteForm", form);
    }

    private void loadQuoteDetailsPageData(Model model,
                                          QuoteViewDto quote,
                                          AddQuoteItemForm addQuoteItemForm,
                                          UpdateQuoteDiscountForm updateQuoteDiscountForm,
                                          ChangeQuoteStatusForm changeQuoteStatusForm,
                                          UpdateQuoteItemForm updateQuoteItemForm,
                                          Long editingItemId,
                                          UpdateQuoteHeaderForm updateQuoteHeaderForm,
                                          boolean editHeader) {
        List<ProductViewDto> products = catalogServiceClient.getAllProducts();
        List<UserViewDto> users = authServiceClient.getAllUsers();
        UserViewDto currentUser = currentUser();
        Map<Long, String> userNames = userNameMap(users);

        model.addAttribute("quote", quote);
        model.addAttribute("products", products);
        model.addAttribute("users", users);
        model.addAttribute("createdByName", userNames.getOrDefault(quote.getCreatedBy(), String.valueOf(quote.getCreatedBy())));
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("addQuoteItemForm", addQuoteItemForm);
        model.addAttribute("updateQuoteDiscountForm", updateQuoteDiscountForm);
        model.addAttribute("changeQuoteStatusForm", changeQuoteStatusForm);
        model.addAttribute("updateQuoteItemForm", updateQuoteItemForm);
        model.addAttribute("editingItemId", editingItemId);
        model.addAttribute("updateQuoteHeaderForm", updateQuoteHeaderForm);
        model.addAttribute("editHeader", editHeader);
    }

    private void loadOrderDetailsPageData(Model model,
                                          OrderViewDto order,
                                          ChangeOrderStatusForm changeOrderStatusForm) {
        List<UserViewDto> users = authServiceClient.getAllUsers();
        UserViewDto currentUser = currentUser();
        Map<Long, String> userNames = userNameMap(users);

        model.addAttribute("order", order);
        model.addAttribute("users", users);
        model.addAttribute("createdByName", userNames.getOrDefault(order.getCreatedBy(), String.valueOf(order.getCreatedBy())));
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("changeOrderStatusForm", changeOrderStatusForm);
    }

    private List<QuoteViewDto> filterQuotesByStatus(List<QuoteViewDto> quotes, String selectedStatus) {
        if (quotes == null) {
            return Collections.emptyList();
        }

        if (selectedStatus == null || selectedStatus.isBlank()) {
            return quotes;
        }

        return quotes.stream()
                .filter(quote -> selectedStatus.equals(String.valueOf(quote.getStatus())))
                .toList();
    }

    private Map<Long, String> userNameMap(List<UserViewDto> users) {
        if (users == null) {
            return Collections.emptyMap();
        }

        return users.stream()
                .collect(Collectors.toMap(
                        UserViewDto::getId,
                        user -> user.getUsername() + " (" + user.getFirstName() + " " + user.getLastName() + ")",
                        (first, second) -> first
                ));
    }

    private UserViewDto currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authServiceClient.getUserByUsername(authentication.getName());
    }

    private Long currentUserId() {
        return currentUser().getId();
    }

    private boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> authority.getAuthority().equals(role));
    }

    private <T> List<T> safeList(Supplier<List<T>> supplier) {
        try {
            List<T> result = supplier.get();
            return result != null ? result : Collections.emptyList();
        } catch (RestClientException ex) {
            return Collections.emptyList();
        }
    }

    private UpdateQuoteDiscountForm buildDiscountFormFromQuote(QuoteViewDto quote) {
        UpdateQuoteDiscountForm form = new UpdateQuoteDiscountForm();
        form.setDiscountType(quote.getDiscountType());
        form.setDiscountValue(quote.getDiscountValue());
        return form;
    }

    private UpdateQuoteHeaderForm buildHeaderFormFromQuote(QuoteViewDto quote) {
        UpdateQuoteHeaderForm form = new UpdateQuoteHeaderForm();
        form.setCustomerCompanyName(quote.getCustomerCompanyName());
        form.setContactPerson(quote.getContactPerson());
        form.setContactEmail(quote.getContactEmail());
        form.setContactPhone(quote.getContactPhone());
        form.setAddress(quote.getAddress());
        form.setComment(quote.getComment());
        form.setValidUntil(quote.getValidUntil());
        return form;
    }
}
