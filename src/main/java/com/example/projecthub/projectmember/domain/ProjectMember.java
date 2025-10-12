package com.example.projecthub.projectmember.domain;

import com.example.projecthub.projectmember.domain.id.ProjectMemberId;
import com.example.projecthub.project.domain.Project;
import com.example.projecthub.user.domain.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "project_members")
public class ProjectMember {

    @EmbeddedId
    private ProjectMemberId projectMemberId;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("projectId")
    @JoinColumn(name = "project_id", referencedColumnName = "id")
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId")
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 50)
    private ProjectRole role;

    @Column(name = "joined_at", nullable = false, updatable = false, insertable = false)
    private LocalDateTime joinedAt;

    public ProjectMember() {}

    public ProjectMemberId getProjectMemberId() {
        return projectMemberId;
    }

    public void setProjectMemberId(ProjectMemberId projectMemberId) {
        this.projectMemberId = projectMemberId;
    }

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ProjectRole getRole() {
        return role;
    }

    public void setRole(ProjectRole role) {
        this.role = role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }

    @Override
    public String toString() {
        return "ProjectMember{" +
                "projectMemberId=" + projectMemberId +
                ", project=" + project +
                ", user=" + user +
                ", role='" + role + '\'' +
                ", joinedAt=" + joinedAt +
                '}';
    }
}
