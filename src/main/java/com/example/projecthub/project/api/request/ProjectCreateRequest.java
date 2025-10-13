package com.example.projecthub.project.api.request;

import com.example.projecthub.project.domain.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class ProjectCreateRequest {
    @NotBlank
    @Pattern(regexp = "^[A-Z0-9]+$", message = "Project key must contain only uppercase letters and digits")
    @Size(max = 30)
    private String projectKey;

    @NotBlank
    @Size(max = 255)
    private String name;

    @Size(max = 500)
    private String description;

    @NotNull
    private ProjectStatus status;

    @NotBlank
    private String visibility;

    private LocalDate startDate;
    private LocalDate endDate;
    private Map<String, Object> metadata = new HashMap<>();

    public ProjectCreateRequest() {}

    public ProjectCreateRequest(String projectKey, String name, String description, ProjectStatus status, String visibility) {
        this.projectKey = projectKey;
        this.name = name;
        this.description = description;
        this.status = status;
        this.visibility = visibility;
        this.metadata = new HashMap<>();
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

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
}
