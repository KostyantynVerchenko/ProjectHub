package com.example.projecthub.projectmember.api.response;

import com.example.projecthub.common.response.UserSummaryResponse;
import com.example.projecthub.projectmember.domain.ProjectMember;
import com.example.projecthub.projectmember.domain.ProjectRole;

import java.time.LocalDateTime;
import java.util.UUID;

public class ProjectMemberResponse {
    private Long projectId;
    private UUID projectUuid;
    private UserSummaryResponse user;
    private ProjectRole role;
    private LocalDateTime joinDate;

    public ProjectMemberResponse(ProjectMember projectMember) {
        if (projectMember.getProject() != null) {
            this.projectId = projectMember.getProject().getId();
            this.projectUuid = projectMember.getProject().getUuid();
        }
        if (projectMember.getUser() != null) {
            this.user = new UserSummaryResponse(projectMember.getUser());
        }
        this.role = projectMember.getRole();
        this.joinDate = projectMember.getJoinedAt();
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public UUID getProjectUuid() {
        return projectUuid;
    }

    public void setProjectUuid(UUID projectUuid) {
        this.projectUuid = projectUuid;
    }

    public UserSummaryResponse getUser() {
        return user;
    }

    public void setUser(UserSummaryResponse user) {
        this.user = user;
    }

    public ProjectRole getRole() {
        return role;
    }

    public void setRole(ProjectRole role) {
        this.role = role;
    }

    public LocalDateTime getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(LocalDateTime joinDate) {
        this.joinDate = joinDate;
    }
}
