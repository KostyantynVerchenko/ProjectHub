package com.example.projecthub.attachment.api;

import com.example.projecthub.attachment.api.response.AttachmentResponse;
import com.example.projecthub.attachment.domain.Attachment;
import com.example.projecthub.task.domain.Task;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.attachment.service.AttachmentService;
import com.example.projecthub.task.service.TaskService;
import com.example.projecthub.user.service.UserService;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.security.Principal;
import java.util.List;

import static org.springframework.http.ResponseEntity.ok;

@Validated
@RestController
@RequestMapping("/api")
public class AttachmentController {
    private final TaskService taskService;
    private final UserService userService;
    private AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService, TaskService taskService, UserService userService) {
        this.attachmentService = attachmentService;
        this.taskService = taskService;
        this.userService = userService;
    }

    @GetMapping("/tasks/{id}/attachments")
    public ResponseEntity<Object> attachments(@PathVariable @Positive Long id, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        Task task = taskService.getTaskForUser(id, user);
        List<Attachment> attachments = attachmentService.getAllAttachmentsByTask(task, user);

        return ok(attachments.stream().map(AttachmentResponse::new).toList());
    }

    @PostMapping("/tasks/{id}/attachments")
    public ResponseEntity<Object> uploadAttachment(@PathVariable @Positive Long id, @RequestPart("file") MultipartFile file, Principal principal) throws IOException {
        User user = userService.findByEmail(principal.getName());
        Task task = taskService.getTaskForUser(id, user);

        Attachment newAttachment = attachmentService.uploadAttachment(user, task, file);
        AttachmentResponse dto = new AttachmentResponse(newAttachment);

        URI attachmentUploadUri = ServletUriComponentsBuilder.fromCurrentContextPath().path("/api/attachments/{id}").buildAndExpand(newAttachment.getId()).toUri();

        return ResponseEntity.created(attachmentUploadUri).body(dto);
    }

    @GetMapping("/attachments/{id}/download")
    public ResponseEntity<Object> downloadAttachment(@PathVariable @Positive Long id, Principal principal) {
        Attachment attachment = attachmentService.getAttachmentById(id);
        Task task = attachment.getTask();
        User user = userService.findByEmail(principal.getName());

        String downloadUrl = attachmentService.downloadAttachmentWithPresignedUrl(user, task, attachment);

        return ResponseEntity.status(302).location(URI.create(downloadUrl)).build();
    }

    @DeleteMapping("/attachments/{id}")
    public ResponseEntity<Object> deleteAttachment(@PathVariable @Positive Long id, Principal principal) {
        Attachment attachment = attachmentService.getAttachmentById(id);
        Task task = attachment.getTask();
        User user = userService.findByEmail(principal.getName());

        attachmentService.deleteAttachment(user, task, attachment);

        return ResponseEntity.noContent().build();
    }

}
