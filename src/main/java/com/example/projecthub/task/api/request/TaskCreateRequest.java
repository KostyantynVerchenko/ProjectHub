package com.example.projecthub.task.api.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public class TaskCreateRequest {
    private Long id;

    @NotBlank
    @Size(max = 255)
    private String title;

    @Size(max = 500)
    private String description;

    @PositiveOrZero
    private Integer estimateMinutes;

    @FutureOrPresent
    private LocalDate dueDate;

    @NotBlank
    @Email
    private String assigneeEmail;

    public TaskCreateRequest() {

    }

    TaskCreateRequest(Long id, String title, String description, Integer estimateMinutes, LocalDate dueDate, String assigneeEmail) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.estimateMinutes = estimateMinutes;
        this.dueDate = dueDate;
        this.assigneeEmail = assigneeEmail;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getAssigneeEmail() {
        return assigneeEmail;
    }

    public void setAssigneeEmail(String assigneeEmail) {
        this.assigneeEmail = assigneeEmail;
    }
}
