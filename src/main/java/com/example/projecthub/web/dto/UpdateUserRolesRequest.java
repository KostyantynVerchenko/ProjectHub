package com.example.projecthub.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public class UpdateUserRolesRequest {
    @NotEmpty
    private Set<@NotBlank String> roles;

    public UpdateUserRolesRequest() {}

    public UpdateUserRolesRequest(Set<@NotBlank String> roles) {
        this.roles = roles;
    }

    public Set<@NotBlank String> getRoles() {
        return roles;
    }

    public void setRoles(Set<@NotBlank String> roles) {
        this.roles = roles;
    }
}
