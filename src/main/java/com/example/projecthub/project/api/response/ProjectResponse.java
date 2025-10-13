package com.example.projecthub.project.api.response;

import com.example.projecthub.project.domain.Project;
import com.example.projecthub.project.domain.ProjectStatus;
import com.example.projecthub.task.domain.Task;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class ProjectResponse {
    private Long id;
    private UUID uuid;
    private String projectKey;
    private String name;
    private String description;
    private ProjectStatus status;
    private String visibility;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long leadId;
    private UUID leadUuid;
    private Long createdById;
    private UUID createdByUuid;
    private Map<String, Object> metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

    public ProjectResponse() {}

    public ProjectResponse(Project project) {
        this.id = project.getId();
        this.uuid = project.getUuid();
        this.projectKey = project.getProjectKey();
        this.name = project.getName();
        this.description = project.getDescription();
        this.status = project.getStatus();
        this.visibility = project.getVisibility();
        this.startDate = project.getStartDate();
        this.endDate = project.getEndDate();
        if (project.getLead() != null) {
            this.leadId = project.getLead().getId();
            this.leadUuid = project.getLead().getUuid();
        }
        if (project.getCreatedBy() != null) {
            this.createdById = project.getCreatedBy().getId();
            this.createdByUuid = project.getCreatedBy().getUuid();
        }
        this.metadata = project.getMetadata() != null ? new LinkedHashMap<>(project.getMetadata()) : Collections.emptyMap();
        this.createdAt = project.getCreatedAt();
        this.updatedAt = project.getUpdatedAt();
        this.deletedAt = project.getDeletedAt();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String getProjectKey() {
        return projectKey;
    }

    public void setProjectKey(String projectKey) {
        this.projectKey = projectKey;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public String getVisibility() {
        return visibility;
    }

    public void setVisibility(String visibility) {
        this.visibility = visibility;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Long getLeadId() {
        return leadId;
    }

    public void setLeadId(Long leadId) {
        this.leadId = leadId;
    }

    public UUID getLeadUuid() {
        return leadUuid;
    }

    public void setLeadUuid(UUID leadUuid) {
        this.leadUuid = leadUuid;
    }

    public Long getCreatedById() {
        return createdById;
    }

    public void setCreatedById(Long createdById) {
        this.createdById = createdById;
    }

    public UUID getCreatedByUuid() {
        return createdByUuid;
    }

    public void setCreatedByUuid(UUID createdByUuid) {
        this.createdByUuid = createdByUuid;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}
