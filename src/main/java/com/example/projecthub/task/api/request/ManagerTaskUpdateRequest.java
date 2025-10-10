package com.example.projecthub.task.api.request;

import com.example.projecthub.task.domain.TaskPriority;

import java.time.LocalDate;

public class ManagerTaskUpdateRequest {

    private String title;
    private String description;
    private Integer estimateMinutes;
    private LocalDate deadline;
    private TaskPriority priority;
    private String assigneeEmail;

    public ManagerTaskUpdateRequest() {

    }

    public ManagerTaskUpdateRequest(String title, String description, Integer estimateMinutes, LocalDate deadline, TaskPriority priority, String assigneeEmail) {
        this.title = title;
        this.description = description;
        this.estimateMinutes = estimateMinutes;
        this.deadline = deadline;
        this.priority = priority;
        this.assigneeEmail = assigneeEmail;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getEstimateMinutes() {
        return estimateMinutes;
    }

    public void setEstimateMinutes(Integer estimateMinutes) {
        this.estimateMinutes = estimateMinutes;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public String getAssigneeEmail() {
        return assigneeEmail;
    }

    public void setAssigneeEmail(String assigneeEmail) {
        this.assigneeEmail = assigneeEmail;
    }
}
