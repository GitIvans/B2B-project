package com.b2bautomation.gateway.config;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.client.RestClientException;

@ControllerAdvice
public class UiExceptionHandler {

    @ExceptionHandler(RestClientException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public String handleServiceUnavailable(RestClientException ex, Model model) {
        model.addAttribute("message", "One of the backend services is temporarily unavailable.");
        model.addAttribute("details", ex.getMessage());
        return "service-unavailable";
    }
}
