package com.example.projecthub.attachment.api.response;

import com.example.projecthub.attachment.domain.Attachment;

import java.time.LocalDateTime;
import java.util.UUID;

public class AttachmentResponse {
    private Long id;
    private Long taskId;
    private UUID taskUuid;
    private Long uploadedById;
    private UUID uploadedByUuid;
    private String filename;
    private String contentType;
    private Long sizeBytes;
    private String storagePath;
    private String checksum;
    private LocalDateTime createdAt;

    public AttachmentResponse() {
    }

    public AttachmentResponse(Attachment attachment) {
        this.id = attachment.getId();
        if (attachment.getTask() != null) {
            this.taskId = attachment.getTask().getId();
            this.taskUuid = attachment.getTask().getUuid();
        }
        if (attachment.getUploadedBy() != null) {
            this.uploadedById = attachment.getUploadedBy().getId();
            this.uploadedByUuid = attachment.getUploadedBy().getUuid();
        }
        this.filename = attachment.getFilename();
        this.contentType = attachment.getContentType();
        this.sizeBytes = attachment.getSizeBytes();
        this.storagePath = attachment.getStoragePath();
        this.checksum = attachment.getChecksum();
        this.createdAt = attachment.getCreatedAt();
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

    public UUID getTaskUuid() {
        return taskUuid;
    }

    public void setTaskUuid(UUID taskUuid) {
        this.taskUuid = taskUuid;
    }

    public Long getUploadedById() {
        return uploadedById;
    }

    public void setUploadedById(Long uploadedById) {
        this.uploadedById = uploadedById;
    }

    public UUID getUploadedByUuid() {
        return uploadedByUuid;
    }

    public void setUploadedByUuid(UUID uploadedByUuid) {
        this.uploadedByUuid = uploadedByUuid;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public Long getSizeBytes() {
        return sizeBytes;
    }

    public void setSizeBytes(Long sizeBytes) {
        this.sizeBytes = sizeBytes;
    }

    public String getStoragePath() {
        return storagePath;
    }

    public void setStoragePath(String storagePath) {
        this.storagePath = storagePath;
    }

    public String getChecksum() {
        return checksum;
    }

    public void setChecksum(String checksum) {
        this.checksum = checksum;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
