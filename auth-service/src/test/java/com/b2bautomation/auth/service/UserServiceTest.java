package com.b2bautomation.auth.service;

import com.b2bautomation.auth.dto.CreateUserRequest;
import com.b2bautomation.auth.dto.UserResponse;
import com.b2bautomation.auth.entity.Role;
import com.b2bautomation.auth.entity.RoleName;
import com.b2bautomation.auth.entity.User;
import com.b2bautomation.auth.repository.RoleRepository;
import com.b2bautomation.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final RoleRepository roleRepository = mock(RoleRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final UserService userService = new UserService(userRepository, roleRepository, passwordEncoder);

    @Test
    void createsUserWithSalesManagerRoleByDefault() {
        CreateUserRequest request = request();

        when(userRepository.existsByUsername("sales2")).thenReturn(false);
        when(userRepository.existsByEmail("sales2@example.com")).thenReturn(false);
        when(roleRepository.findByName(RoleName.SALES_MANAGER)).thenReturn(Optional.of(new Role(RoleName.SALES_MANAGER)));
        when(passwordEncoder.encode("secret")).thenReturn("encoded-secret");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.createUser(request);

        assertThat(response.getUsername()).isEqualTo("sales2");
        assertThat(response.getRoles()).containsExactly("SALES_MANAGER");
        verify(passwordEncoder).encode("secret");
    }

    @Test
    void rejectsDuplicateUsername() {
        CreateUserRequest request = request();
        when(userRepository.existsByUsername("sales2")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Username already exists");
    }

    @Test
    void resolvesExplicitApproverRole() {
        CreateUserRequest request = request();
        request.setRoles(Set.of("approver"));

        when(roleRepository.findByName(RoleName.APPROVER)).thenReturn(Optional.of(new Role(RoleName.APPROVER)));
        when(passwordEncoder.encode("secret")).thenReturn("encoded-secret");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.createUser(request);

        assertThat(response.getRoles()).containsExactly("APPROVER");
    }

    @Test
    void rejectsAdminRoleDuringRegistration() {
        CreateUserRequest request = request();
        request.setRoles(Set.of("ADMIN"));

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Role is not allowed for registration: ADMIN");
    }

    @Test
    void returnsAuthenticationUserWithPasswordHash() {
        User user = new User();
        user.setUsername("sales2");
        user.setEmail("sales2@example.com");
        user.setPasswordHash("$2a$10$hash");
        user.setFirstName("Sales");
        user.setLastName("Two");
        user.setActive(true);
        user.setRoles(Set.of(new Role(RoleName.SALES_MANAGER)));
        when(userRepository.findByUsername("sales2")).thenReturn(Optional.of(user));

        var response = userService.getAuthUserByUsername("sales2");

        assertThat(response.getUsername()).isEqualTo("sales2");
        assertThat(response.getPasswordHash()).isEqualTo("$2a$10$hash");
        assertThat(response.getRoles()).containsExactly("SALES_MANAGER");
    }

    private CreateUserRequest request() {
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("sales2");
        request.setEmail("sales2@example.com");
        request.setPassword("secret");
        request.setFirstName("Sales");
        request.setLastName("Two");
        return request;
    }
}
