package com.example.projecthub.project.api.request;

import com.example.projecthub.project.domain.ProjectStatus;

public class ProjectCreateRequest {
    private String projectKey;
    private String name;
    private String description;
    private ProjectStatus status;
    private String visibility;

    public ProjectCreateRequest() {}

    public ProjectCreateRequest(String projectKey, String name, String description, ProjectStatus status, String visibility) {
        this.projectKey = projectKey;
        this.name = name;
        this.description = description;
        this.status = status;
        this.visibility = visibility;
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
}
