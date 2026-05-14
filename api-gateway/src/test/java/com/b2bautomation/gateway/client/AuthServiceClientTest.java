package com.b2bautomation.gateway.client;

import com.b2bautomation.gateway.dto.AuthUserViewDto;
import com.b2bautomation.gateway.dto.CreateUserRequest;
import com.b2bautomation.gateway.dto.UserViewDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;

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
                .andRespond(withSuccess("[{\"id\":1,\"username\":\"admin\"}]", MediaType.APPLICATION_JSON));

        List<UserViewDto> users = client.getAllUsers();

        assertThat(users).hasSize(1);
        assertThat(users.get(0).getUsername()).isEqualTo("admin");
        server.verify();
    }

    @Test
    void getsUserByUsername() {
        server.expect(requestTo("http://auth-service/api/users/by-username/sales"))
                .andExpect(method(GET))
                .andRespond(withSuccess("{\"id\":2,\"username\":\"sales\"}", MediaType.APPLICATION_JSON));

        UserViewDto user = client.getUserByUsername("sales");

        assertThat(user.getId()).isEqualTo(2L);
        assertThat(user.getUsername()).isEqualTo("sales");
        server.verify();
    }

    @Test
    void getsAuthUserByUsername() {
        server.expect(requestTo("http://auth-service/api/users/authentication/sales"))
                .andExpect(method(GET))
                .andRespond(withSuccess("{\"id\":2,\"username\":\"sales\",\"passwordHash\":\"$2a$hash\",\"active\":true,\"roles\":[\"SALES_MANAGER\"]}", MediaType.APPLICATION_JSON));

        AuthUserViewDto user = client.getAuthUserByUsername("sales");

        assertThat(user.getUsername()).isEqualTo("sales");
        assertThat(user.getPasswordHash()).isEqualTo("$2a$hash");
        assertThat(user.getRoles()).containsExactly("SALES_MANAGER");
        server.verify();
    }

    @Test
    void createsUser() {
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("new_sales");

        server.expect(requestTo("http://auth-service/api/users"))
                .andExpect(method(POST))
                .andRespond(withSuccess("{\"id\":4,\"username\":\"new_sales\"}", MediaType.APPLICATION_JSON));

        UserViewDto user = client.createUser(request);

        assertThat(user.getId()).isEqualTo(4L);
        assertThat(user.getUsername()).isEqualTo("new_sales");
        server.verify();
    }
}
