package com.example.projecthub.comment.api.response;

import com.example.projecthub.comment.domain.Comment;

import java.time.LocalDateTime;

public class CommentResponse {

    private Long id;
    private Long taskId;
    private Long authorId;
    private String body;
    private LocalDateTime editedAt;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;

    public CommentResponse() {}

    public CommentResponse(Comment comment) {
        this.id = comment.getId();
        this.taskId = comment.getTask() != null ? comment.getTask().getId() : null;
        this.authorId = comment.getAuthor() != null ? comment.getAuthor().getId() : null;
        this.body = comment.getBody();
        this.editedAt = comment.getEditedAt();
        this.createdAt = comment.getCreatedAt();
        this.deletedAt = comment.getDeletedAt();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public LocalDateTime getEditedAt() {
        return editedAt;
    }

    public void setEditedAt(LocalDateTime editedAt) {
        this.editedAt = editedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}
