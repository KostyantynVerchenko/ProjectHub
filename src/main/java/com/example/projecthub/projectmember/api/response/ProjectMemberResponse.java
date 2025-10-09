package com.example.projecthub.projectmember.api.response;

import com.example.projecthub.common.response.UserSummaryResponse;

import java.time.LocalDateTime;

public class ProjectMemberResponse {
    private UserSummaryResponse user;
    private String role;
    private LocalDateTime joinDate;

    public ProjectMemberResponse(UserSummaryResponse user, String role, LocalDateTime joinDate) {
        this.user = user;
        this.role = role;
        this.joinDate = joinDate;
    }

    public UserSummaryResponse getUser() {
        return user;
    }

    public void setUser(UserSummaryResponse user) {
        this.user = user;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(LocalDateTime joinDate) {
        this.joinDate = joinDate;
    }
}
