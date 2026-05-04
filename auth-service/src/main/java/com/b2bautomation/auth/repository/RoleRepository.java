package com.b2bautomation.auth.repository;

import com.b2bautomation.auth.entity.Role;
import com.b2bautomation.auth.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}