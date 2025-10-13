package com.example.projecthub.comment.service;

import com.example.projecthub.comment.domain.Comment;
import com.example.projecthub.notification.service.NotificationService;
import com.example.projecthub.task.domain.Task;
import com.example.projecthub.task.service.TaskPermissionService;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.comment.repository.CommentRepository;
import com.example.projecthub.comment.api.response.CommentResponse;
import com.example.projecthub.task.service.TaskHistoryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class CommentService {
    private final TaskHistoryService taskHistoryService;
    private final NotificationService notificationService;
    private CommentRepository commentRepository;
    private ObjectMapper objectMapper;
    private final TaskPermissionService taskPermissionService;

    public CommentService(CommentRepository commentRepository, ObjectMapper objectMapper, TaskHistoryService taskHistoryService, NotificationService notificationService, TaskPermissionService taskPermissionService) {
        this.commentRepository = commentRepository;
        this.objectMapper = objectMapper;
        this.taskHistoryService = taskHistoryService;
        this.notificationService = notificationService;
        this.taskPermissionService = taskPermissionService;
    }

    @Transactional
    public Comment addComment(Task task, User author, String body) {
        taskPermissionService.assertCanParticipate(task, author);

        Comment comment = new Comment();

        comment.setAuthor(author);
        comment.setBody(body);
        comment.setTask(task);

        Comment savedComment = commentRepository.save(comment);

        notificationService.sendCommentNotification(
                author,
                Map.of(
                        "event", "COMMENT",
                        "taskId", task.getId(),
                        "taskKey", task.getKey(),
                        "projectId", task.getProject().getId(),
                        "projectKey", task.getProject().getProjectKey(),
                        "commentId", savedComment.getId(),
                        "authorId", author.getId(),
                        "authorDisplayName", author.getDisplayName(),
                        "body", savedComment.getBody()
                )
        );

        try {
            CommentResponse dto = new CommentResponse(savedComment);
            String json = objectMapper.writeValueAsString(dto);

            taskHistoryService.saveTask(task, author, "CREATE_COMMENT", null, json, "Comment created by user: " + author.getFirstName() + " " + author.getLastName());

            return savedComment;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize comment", e);
        }
    }

    public List<Comment> getComments(Task task) {
        return commentRepository.getCommentsByTask(task);
    }

    @Transactional
    public Comment updateComment(Task task, User user, Comment comment, String body) {
        taskPermissionService.assertCanEditComment(task, comment, user);

        try {
            CommentResponse oldDto = new CommentResponse(comment);
            String oldJson = objectMapper.writeValueAsString(oldDto);

            comment.setBody(body);
            comment.setEditedAt(LocalDateTime.now());

            Comment savedComment = commentRepository.save(comment);

            CommentResponse dto = new CommentResponse(savedComment);
            String json = objectMapper.writeValueAsString(dto);

            taskHistoryService.saveTask(task, user, "UPDATE_COMMENT", oldJson, json, "Comment updated by user: " + user.getFirstName() + " " + user.getLastName());

            return savedComment;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize comment", e);
        }
    }

    @Transactional
    public void deleteComment(Task task, User user, Comment comment) {
        taskPermissionService.assertCanEditComment(task, comment, user);

        try {
            CommentResponse dto = new CommentResponse(comment);
            String json = objectMapper.writeValueAsString(dto);

            taskHistoryService.saveTask(task, user, "DELETE_COMMENT", json, null, "Comment deleted by user: " + user.getFirstName() + " " + user.getLastName());

            comment.setDeletedAt(LocalDateTime.now());
            commentRepository.save(comment);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize comment", e);
        }
    }

    public Comment getCommentById(Long id) {
        Comment comment = commentRepository.getCommentById(id);
        if (comment == null) {
            throw new RuntimeException("Comment with id " + id + " not found");
        }
        return comment;
    }
}
