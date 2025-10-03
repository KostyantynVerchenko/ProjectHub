package com.example.projecthub.web.controllers;

import com.example.projecthub.entities.Attachment;
import com.example.projecthub.entities.Task;
import com.example.projecthub.entities.User;
import com.example.projecthub.services.AttachmentService;
import com.example.projecthub.services.S3Service;
import com.example.projecthub.services.TaskService;
import com.example.projecthub.services.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.Principal;
import java.util.List;

@Controller
public class AttachmentController {
    private final TaskService taskService;
    private final UserService userService;
    private final S3Service s3Service;
    private AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService, TaskService taskService, UserService userService, S3Service s3Service) {
        this.attachmentService = attachmentService;
        this.taskService = taskService;
        this.userService = userService;
        this.s3Service = s3Service;
    }

    @GetMapping("/tasks/{id}/attachments")
    public String attachments(@PathVariable Long id, Model model) {
        Task task = taskService.getTaskById(id);
        model.addAttribute("task", task);
        List<Attachment> attachments = attachmentService.getAllAttachmentsByTask(task);
        model.addAttribute("attachments", attachments);

        return "attachments/task-attachments";
    }

    @PostMapping("/tasks/{id}/attachments/upload")
    public String uploadAttachment(@PathVariable Long id, @RequestParam MultipartFile file, Principal principal) throws IOException {
        Task task = taskService.getTaskById(id);
        User user = userService.findByEmail(principal.getName());

        attachmentService.uploadAttachment(user, task, file);

        return "redirect:/tasks/" + task.getId() + "/attachments";
    }

    @GetMapping("/attachments/{id}/download")
    public String downloadAttachment(@PathVariable Long id, Principal principal) {
        Attachment attachment = attachmentService.getAttachmentById(id);
        Task task = attachment.getTask();
        User user = userService.findByEmail(principal.getName());
        String downloadUrl = attachmentService.downloadAttachmentWithPresignedUrl(user, task, attachment);
        return "redirect:" + downloadUrl;
    }

    @PostMapping("/attachments/{id}/delete")
    public String deleteAttachment(@PathVariable Long id, Principal principal) {
        Attachment attachment = attachmentService.getAttachmentById(id);
        Task task = attachment.getTask();
        User user = userService.findByEmail(principal.getName());
        attachmentService.deleteAttachment(user, task, attachment);
        return "redirect:/tasks/" + task.getId() + "/attachments";
    }

}
