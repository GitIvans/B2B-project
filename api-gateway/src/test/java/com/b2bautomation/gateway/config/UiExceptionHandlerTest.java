package com.b2bautomation.gateway.config;

import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;
import org.springframework.web.client.ResourceAccessException;

import static org.assertj.core.api.Assertions.assertThat;

class UiExceptionHandlerTest {

    @Test
    void handlesBackendServiceUnavailableErrors() {
        UiExceptionHandler handler = new UiExceptionHandler();
        ConcurrentModel model = new ConcurrentModel();

        String viewName = handler.handleServiceUnavailable(new ResourceAccessException("connection refused"), model);

        assertThat(viewName).isEqualTo("service-unavailable");
        assertThat(model.getAttribute("message")).isEqualTo("One of the backend services is temporarily unavailable.");
        assertThat(model.getAttribute("details")).isEqualTo("connection refused");
    }
}
