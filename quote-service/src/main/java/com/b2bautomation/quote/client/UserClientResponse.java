package com.b2bautomation.quote.client;

import java.util.Set;

public class UserClientResponse {

    private Long id;
    private String username;
    private Set<String> roles;

    public UserClientResponse() {
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }
}
