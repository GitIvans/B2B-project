package com.b2bautomation.auth.service;

import com.b2bautomation.auth.dto.AuthUserResponse;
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

    private static final Set<RoleName> REGISTRATION_ALLOWED_ROLES = Set.of(
            RoleName.SALES_MANAGER,
            RoleName.APPROVER
    );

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
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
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

    @Transactional(readOnly = true)
    public AuthUserResponse getAuthUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found with username: " + username));
        return mapToAuthResponse(user);
    }

    private Set<Role> resolveRoles(Set<String> requestedRoles) {
        Set<String> roleNames = (requestedRoles == null || requestedRoles.isEmpty())
                ? Set.of(RoleName.SALES_MANAGER.name())
                : requestedRoles;

        return roleNames.stream()
                .map(String::trim)
                .map(String::toUpperCase)
                .map(this::parseRoleName)
                .map(this::findRoleByName)
                .collect(Collectors.toSet());
    }

    private RoleName parseRoleName(String value) {
        RoleName roleName;
        try {
            roleName = RoleName.valueOf(value);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid role: " + value);
        }

        if (!REGISTRATION_ALLOWED_ROLES.contains(roleName)) {
            throw new IllegalArgumentException("Role is not allowed for registration: " + roleName);
        }

        return roleName;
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

    private AuthUserResponse mapToAuthResponse(User user) {
        Set<String> roles = user.getRoles()
                .stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        return new AuthUserResponse(
                user.getId(),
                user.getUsername(),
                user.getPasswordHash(),
                user.getActive(),
                roles
        );
    }
}
