package com.example.projecthub.projectmember.api.request;

import com.example.projecthub.projectmember.domain.ProjectRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ProjectMemberAddRequest {
    @Email
    @NotBlank
    private String email;

    @NotNull
    private ProjectRole role;

    public ProjectMemberAddRequest() {}

    public ProjectMemberAddRequest(String email, ProjectRole role) {
        this.email = email;
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public ProjectRole getRole() {
        return role;
    }

    public void setRole(ProjectRole role) {
        this.role = role;
    }
}
