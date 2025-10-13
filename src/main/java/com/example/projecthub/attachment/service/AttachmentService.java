package com.example.projecthub.attachment.service;

import com.example.projecthub.attachment.domain.Attachment;
import com.example.projecthub.infrastructure.storage.s3.S3Service;
import com.example.projecthub.task.domain.Task;
import com.example.projecthub.task.service.TaskPermissionService;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.attachment.repository.AttachmentRepository;
import com.example.projecthub.attachment.api.response.AttachmentResponse;
import com.example.projecthub.task.service.TaskHistoryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class AttachmentService {
    private S3Service s3Service;
    private AttachmentRepository attachmentRepository;
    private ObjectMapper objectMapper;
    private TaskHistoryService taskHistoryService;
    private TaskPermissionService taskPermissionService;

    public AttachmentService(S3Service s3Service, AttachmentRepository attachmentRepository, ObjectMapper objectMapper, TaskHistoryService taskHistoryService, TaskPermissionService taskPermissionService) {
        this.s3Service = s3Service;
        this.attachmentRepository = attachmentRepository;
        this.objectMapper = objectMapper;
        this.taskHistoryService = taskHistoryService;
        this.taskPermissionService = taskPermissionService;
    }

    public List<Attachment> getAllAttachmentsByTask(Task task, User user) {
        taskPermissionService.assertCanViewTask(task, user);
        return attachmentRepository.findAllByTask(task);
    }

    @Transactional
    public Attachment uploadAttachment(User user, Task task, MultipartFile file) throws IOException {
        taskPermissionService.assertCanUploadAttachment(task, user);

        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        String fileName = file.getOriginalFilename();
        String contentType = file.getContentType();
        Long sizeBytes = file.getSize();

        String key = s3Service.uploadFile(task.getId(), file);

        Attachment attachment = new Attachment();
        attachment.setTask(task);
        attachment.setUploadedBy(user);
        attachment.setFilename(fileName);
        attachment.setSizeBytes(sizeBytes);
        attachment.setContentType(contentType);
        attachment.setStoragePath(key);

        Attachment savedAttachment = attachmentRepository.save(attachment);

        try {
            AttachmentResponse dto = new AttachmentResponse(savedAttachment);
            String json = objectMapper.writeValueAsString(dto);

            taskHistoryService.saveTask(task, user, "UPLOAD_ATTACHMENT", null, json, "Attachment uploaded by user: " + user.getFirstName() + " " + user.getLastName());

            return savedAttachment;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert file to json", e);
        }
    }

    public Attachment getAttachmentById(Long attachmentId) {
        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new IllegalArgumentException("Attachment not found"));

        String key = attachment.getStoragePath();
        if (!s3Service.exists(key)) {
            throw new IllegalArgumentException("File does not exist");
        }

        return attachment;
    }

    public String downloadAttachmentWithPresignedUrl(User user, Task task, Attachment attachment) {
        taskPermissionService.assertCanViewTask(task, user);

        String key = attachment.getStoragePath();
        String filename = attachment.getFilename();
        if (!s3Service.exists(key)) {
            throw new IllegalArgumentException("File does not exist");
        }

        try {
            AttachmentResponse dto = new AttachmentResponse(attachment);
            String json = objectMapper.writeValueAsString(dto);

            taskHistoryService.saveTask(task, user, "ATTACHMENT_DOWNLOAD", null, json, "Attachment downloaded with presigned URL by user: " + user.getFirstName() + " " + user.getLastName());

            return s3Service.generatePresignedDownloadUrl(key, filename, 5);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert file to json", e);
        }
    }

    @Transactional
    public void deleteAttachment(User user, Task task, Attachment attachment) {
        taskPermissionService.assertCanDeleteAttachment(task, attachment, user);

        String key = attachment.getStoragePath();

        try {
            AttachmentResponse dto = new AttachmentResponse(attachment);
            String json = objectMapper.writeValueAsString(dto);

            taskHistoryService.saveTask(task, user, "DELETE_ATTACHMENT", json, null, "Attachment deleted from db and S3 by user: " + user.getFirstName() + " " + user.getLastName());

            if (s3Service.exists(key)) {
                s3Service.deleteFile(key);
            }
            attachmentRepository.delete(attachment);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert file to json", e);
        }
    }

}
