package com.b2bautomation.gateway.client;

import com.b2bautomation.gateway.dto.AuthUserViewDto;
import com.b2bautomation.gateway.dto.CreateUserRequest;
import com.b2bautomation.gateway.dto.UserViewDto;
import org.springframework.http.HttpEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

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

    public List<UserViewDto> getAllUsers() {
        return restTemplate.exchange(
                authServiceBaseUrl + "/api/users",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<UserViewDto>>() {}
        ).getBody();
    }

    public UserViewDto getUserByUsername(String username) {
        return restTemplate.getForObject(
                authServiceBaseUrl + "/api/users/by-username/" + username,
                UserViewDto.class
        );
    }

    public AuthUserViewDto getAuthUserByUsername(String username) {
        return restTemplate.getForObject(
                authServiceBaseUrl + "/api/users/authentication/" + username,
                AuthUserViewDto.class
        );
    }

    public UserViewDto createUser(CreateUserRequest request) {
        return restTemplate.postForObject(
                authServiceBaseUrl + "/api/users",
                new HttpEntity<>(request),
                UserViewDto.class
        );
    }
}
