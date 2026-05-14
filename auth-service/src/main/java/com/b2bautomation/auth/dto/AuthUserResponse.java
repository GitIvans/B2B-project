package com.b2bautomation.auth.dto;

import java.util.Set;

public class AuthUserResponse {

    private Long id;
    private String username;
    private String passwordHash;
    private Boolean active;
    private Set<String> roles;

    public AuthUserResponse(Long id, String username, String passwordHash, Boolean active, Set<String> roles) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.active = active;
        this.roles = roles;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Boolean getActive() {
        return active;
    }

    public Set<String> getRoles() {
        return roles;
    }
}
