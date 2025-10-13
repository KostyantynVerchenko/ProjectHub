package com.example.projecthub.task.api.request;

import com.example.projecthub.task.domain.TaskPriority;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public class ManagerTaskUpdateRequest {

    @NotBlank
    @Size(max = 255)
    private String title;

    @Size(max = 500)
    private String description;

    @PositiveOrZero
    private Integer estimateMinutes;

    @FutureOrPresent
    private LocalDate deadline;

    @NotNull
    private TaskPriority priority;

    @NotBlank
    @Email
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
