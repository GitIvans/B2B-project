package com.b2bautomation.quote.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

@Component
public class AuthServiceClient {

    private final RestTemplate restTemplate;
    private final String authServiceBaseUrl;

    public AuthServiceClient(RestTemplate restTemplate,
                             @Value("${auth-service.base-url}") String authServiceBaseUrl) {
        this.restTemplate = restTemplate;
        this.authServiceBaseUrl = authServiceBaseUrl;
    }

    public List<UserClientResponse> getAllUsers() {
        try {
            List<UserClientResponse> users = restTemplate.exchange(
                    authServiceBaseUrl + "/api/users",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<UserClientResponse>>() {}
            ).getBody();
            return users != null ? users : Collections.emptyList();
        } catch (RestClientException ex) {
            return Collections.emptyList();
        }
    }
}
