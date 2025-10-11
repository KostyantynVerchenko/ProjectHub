package com.example.projecthub.projectmember.api.request;

import com.example.projecthub.projectmember.domain.ProjectRole;
import jakarta.validation.constraints.NotNull;

public class ProjectMemberRoleUpdateRequest {
    @NotNull
    private ProjectRole role;

    public ProjectMemberRoleUpdateRequest() {

    }

    public ProjectMemberRoleUpdateRequest(ProjectRole role) {
        this.role = role;
    }

    public ProjectRole getRole() {
        return role;
    }

    public void setRole(ProjectRole role) {
        this.role = role;
    }
}
