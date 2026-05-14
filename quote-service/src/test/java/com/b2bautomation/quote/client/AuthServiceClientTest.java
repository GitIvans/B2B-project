package com.b2bautomation.quote.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class AuthServiceClientTest {

    private MockRestServiceServer server;
    private AuthServiceClient client;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        server = MockRestServiceServer.createServer(restTemplate);
        client = new AuthServiceClient(restTemplate, "http://auth-service");
    }

    @Test
    void getsAllUsers() {
        server.expect(requestTo("http://auth-service/api/users"))
                .andExpect(method(GET))
                .andRespond(withSuccess("[{\"id\":3,\"username\":\"director\",\"roles\":[\"APPROVER\"]}]", MediaType.APPLICATION_JSON));

        List<UserClientResponse> users = client.getAllUsers();

        assertThat(users).hasSize(1);
        assertThat(users.get(0).getUsername()).isEqualTo("director");
        assertThat(users.get(0).getRoles()).contains("APPROVER");
        server.verify();
    }

    @Test
    void returnsEmptyListWhenAuthServiceFails() {
        server.expect(requestTo("http://auth-service/api/users"))
                .andExpect(method(GET))
                .andRespond(withServerError());

        List<UserClientResponse> users = client.getAllUsers();

        assertThat(users).isEmpty();
        server.verify();
    }
}
