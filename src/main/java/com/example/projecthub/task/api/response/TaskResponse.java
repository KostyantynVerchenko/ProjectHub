package com.example.projecthub.task.api.response;

import com.example.projecthub.comment.api.response.CommentResponse;
import com.example.projecthub.comment.domain.Comment;
import com.example.projecthub.tag.api.response.TaskTagResponse;
import com.example.projecthub.task.domain.Task;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class TaskResponse {
    private Long id;
    private UUID uuid;
    private Long projectId;
    private UUID projectUuid;
    private String key;
    private String title;
    private String description;
    private String status;
    private String priority;
    private Integer estimateMinutes;
    private Integer timeSpentMinutes;
    private Integer progressPercent;
    private LocalDate dueDate;
    private Long reporterId;
    private Long assigneeId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<CommentResponse> comments;
    private List<TaskTagResponse> tags;

    public TaskResponse(Task task) {
        this.id = task.getId();
        this.uuid = task.getUuid();
        if (task.getProject() != null) {
            this.projectId = task.getProject().getId();
            this.projectUuid = task.getProject().getUuid();
        }
        this.key = task.getKey();
        this.title = task.getTitle();
        this.description = task.getDescription();
        this.status = task.getStatus() != null ? task.getStatus().name() : null;
        this.priority = task.getPriority() != null ? task.getPriority().name() : null;
        this.estimateMinutes = task.getEstimateMinutes();
        this.timeSpentMinutes = task.getTimeSpentMinutes();
        this.progressPercent = task.getProgressPercent();
        this.dueDate = task.getDueDate();
        this.reporterId = task.getReporter() != null ? task.getReporter().getId() : null;
        this.assigneeId = task.getAssignee() != null ? task.getAssignee().getId() : null;
        this.createdAt = task.getCreatedAt();
        this.updatedAt = task.getUpdatedAt();
        this.comments = new ArrayList<>();

        if (task.getTags() != null) {
            this.tags = task.getTags().stream().map(TaskTagResponse::new).collect(Collectors.toList());
        } else {
            this.tags = new ArrayList<>();
        }
    }

    public TaskResponse(Task task, List<Comment> comments) {
        this(task);
        if (comments != null) {
            this.comments = comments.stream().map(CommentResponse::new).toList();
        } else {
            this.comments = new ArrayList<>();
        }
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

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public UUID getProjectUuid() {
        return projectUuid;
    }

    public void setProjectUuid(UUID projectUuid) {
        this.projectUuid = projectUuid;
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

    public Long getReporterId() {
        return reporterId;
    }

    public void setReporterId(Long reporterId) {
        this.reporterId = reporterId;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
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

    public List<CommentResponse> getComments() {
        return comments;
    }

    public void setComments(List<CommentResponse> comments) {
        this.comments = comments;
    }

    public List<TaskTagResponse> getTags() {
        return tags;
    }

    public void setTags(List<TaskTagResponse> tags) {
        this.tags = tags;
    }
}
