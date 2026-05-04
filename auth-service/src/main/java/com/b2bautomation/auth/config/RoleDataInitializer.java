package com.b2bautomation.auth.config;

import com.b2bautomation.auth.entity.Role;
import com.b2bautomation.auth.entity.RoleName;
import com.b2bautomation.auth.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class RoleDataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public RoleDataInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) {
        createRoleIfNotExists(RoleName.ADMIN);
        createRoleIfNotExists(RoleName.SALES_MANAGER);
        createRoleIfNotExists(RoleName.APPROVER);
    }

    private void createRoleIfNotExists(RoleName roleName) {
        roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(new Role(roleName)));
    }
}
