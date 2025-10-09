package com.example.projecthub.task.api;

import com.example.projecthub.task.domain.Task;

import java.time.LocalDate;
import java.util.UUID;

public class TaskDTO {
    private Long id;
    private UUID uuid;
    private String key;
    private String title;
    private String description;
    private String status;
    private String priority;
    private Integer estimateMinutes;
    private Integer timeSpentMinutes;
    private Integer progressPercent;
    private LocalDate dueDate;

    public TaskDTO(Task task) {
        this.id = task.getId();
        this.uuid = task.getUuid();
        this.key = task.getKey();
        this.title = task.getTitle();
        this.description = task.getDescription();
        this.status = task.getStatus() != null ? task.getStatus().name() : null;
        this.priority = task.getPriority() != null ? task.getPriority().name() : null;
        this.estimateMinutes = task.getEstimateMinutes();
        this.timeSpentMinutes = task.getTimeSpentMinutes();
        this.progressPercent = task.getProgressPercent();
        this.dueDate = task.getDueDate();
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

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public Integer getEstimateMinutes() {
        return estimateMinutes;
    }

    public void setEstimateMinutes(Integer estimateMinutes) {
        this.estimateMinutes = estimateMinutes;
    }

    public Integer getTimeSpentMinutes() {
        return timeSpentMinutes;
    }

    public void setTimeSpentMinutes(Integer timeSpentMinutes) {
        this.timeSpentMinutes = timeSpentMinutes;
    }

    public Integer getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(Integer progressPercent) {
        this.progressPercent = progressPercent;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
}
