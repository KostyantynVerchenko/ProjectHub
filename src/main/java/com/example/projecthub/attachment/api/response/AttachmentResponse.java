package com.example.projecthub.attachment.api.response;

import com.example.projecthub.attachment.domain.Attachment;

import java.time.LocalDateTime;

public class AttachmentResponse {
    private Long id;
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
