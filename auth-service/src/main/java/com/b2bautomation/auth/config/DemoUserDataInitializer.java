package com.b2bautomation.auth.config;

import com.b2bautomation.auth.entity.Role;
import com.b2bautomation.auth.entity.RoleName;
import com.b2bautomation.auth.entity.User;
import com.b2bautomation.auth.repository.RoleRepository;
import com.b2bautomation.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@Order(2)
public class DemoUserDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoUserDataInitializer(UserRepository userRepository,
                                   RoleRepository roleRepository,
                                   PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createUserIfNotExists("admin", "admin@example.com", "Admin", "User", "admin123", RoleName.ADMIN);
        createUserIfNotExists("sales", "sales@example.com", "Sales", "Manager", "sales123", RoleName.SALES_MANAGER);
        createUserIfNotExists("director", "director@example.com", "Director", "Approver", "director123", RoleName.APPROVER);
    }

    private void createUserIfNotExists(String username,
                                       String email,
                                       String firstName,
                                       String lastName,
                                       String password,
                                       RoleName roleName) {
        if (userRepository.existsByUsername(username)) {
            return;
        }

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException("Role not found: " + roleName));

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setActive(true);
        user.setRoles(Set.of(role));

        userRepository.save(user);
    }
}
