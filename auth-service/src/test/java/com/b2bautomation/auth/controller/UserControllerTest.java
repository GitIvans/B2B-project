package com.b2bautomation.auth.controller;

import com.b2bautomation.auth.dto.CreateUserRequest;
import com.b2bautomation.auth.dto.UserResponse;
import com.b2bautomation.auth.service.UserService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserControllerTest {

    private final UserService userService = mock(UserService.class);
    private final UserController controller = new UserController(userService);

    @Test
    void createsUser() {
        CreateUserRequest request = new CreateUserRequest();
        UserResponse response = user(1L, "sales");
        when(userService.createUser(request)).thenReturn(response);

        UserResponse result = controller.createUser(request);

        assertThat(result).isSameAs(response);
        verify(userService).createUser(request);
    }

    @Test
    void getsAllUsers() {
        when(userService.getAllUsers()).thenReturn(List.of(user(1L, "admin")));

        List<UserResponse> result = controller.getAllUsers();

        assertThat(result).hasSize(1);
        verify(userService).getAllUsers();
    }

    @Test
    void getsUserByUsername() {
        when(userService.getUserByUsername("director")).thenReturn(user(3L, "director"));

        UserResponse result = controller.getUserByUsername("director");

        assertThat(result.getId()).isEqualTo(3L);
        assertThat(result.getUsername()).isEqualTo("director");
        verify(userService).getUserByUsername("director");
    }

    @Test
    void getsAuthUserByUsername() {
        when(userService.getAuthUserByUsername("sales")).thenReturn(
                new com.b2bautomation.auth.dto.AuthUserResponse(2L, "sales", "$2a$hash", true, Set.of("SALES_MANAGER"))
        );

        var result = controller.getAuthUserByUsername("sales");

        assertThat(result.getUsername()).isEqualTo("sales");
        assertThat(result.getPasswordHash()).isEqualTo("$2a$hash");
        verify(userService).getAuthUserByUsername("sales");
    }

    private UserResponse user(Long id, String username) {
        return new UserResponse(id, username, username + "@example.com", username, "User", true, Set.of("SALES_MANAGER"), null, null);
    }
}
