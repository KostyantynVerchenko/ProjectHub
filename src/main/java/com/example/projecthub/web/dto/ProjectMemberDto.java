package com.example.projecthub.web.dto;

import java.time.LocalDateTime;

public class ProjectMemberDto {
    private UserDto user;
    private String role;
    private LocalDateTime joinDate;

    public ProjectMemberDto(UserDto user, String role, LocalDateTime joinDate) {
        this.user = user;
        this.role = role;
        this.joinDate = joinDate;
    }

    public UserDto getUser() {
        return user;
    }

    public void setUser(UserDto user) {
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
