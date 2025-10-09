package com.example.projecthub.user.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public class UserRolesUpdateRequest {
    @NotEmpty
    private Set<@NotBlank String> roles;

    public UserRolesUpdateRequest() {}

    public UserRolesUpdateRequest(Set<@NotBlank String> roles) {
        this.roles = roles;
    }

    public Set<@NotBlank String> getRoles() {
        return roles;
    }

    public void setRoles(Set<@NotBlank String> roles) {
        this.roles = roles;
    }
}
