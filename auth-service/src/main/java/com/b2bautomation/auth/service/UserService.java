package com.b2bautomation.auth.service;

import com.b2bautomation.auth.dto.CreateUserRequest;
import com.b2bautomation.auth.dto.UserResponse;
import com.b2bautomation.auth.entity.Role;
import com.b2bautomation.auth.entity.RoleName;
import com.b2bautomation.auth.entity.User;
import com.b2bautomation.auth.repository.RoleRepository;
import com.b2bautomation.auth.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setActive(request.getActive() != null ? request.getActive() : true);

        Set<Role> roles = resolveRoles(request.getRoles());
        user.setRoles(roles);

        User savedUser = userRepository.save(user);

        return mapToResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public java.util.List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found with username: " + username));
        return mapToResponse(user);
    }

    private Set<Role> resolveRoles(Set<String> requestedRoles) {
        Set<String> roleNames = (requestedRoles == null || requestedRoles.isEmpty())
                ? Set.of(RoleName.SALES_MANAGER.name())
                : requestedRoles;

        return roleNames.stream()
                .map(String::trim)
                .map(String::toUpperCase)
                .map(RoleName::valueOf)
                .map(this::findRoleByName)
                .collect(Collectors.toSet());
    }

    private Role findRoleByName(RoleName roleName) {
        return roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleName));
    }

    private UserResponse mapToResponse(User user) {
        Set<String> roles = user.getRoles()
                .stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getActive(),
                roles,
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
