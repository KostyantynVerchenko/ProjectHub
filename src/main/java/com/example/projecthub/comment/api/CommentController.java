package com.example.projecthub.comment.api;

import com.example.projecthub.comment.api.request.CommentCreateRequest;
import com.example.projecthub.comment.api.response.CommentResponse;
import com.example.projecthub.comment.domain.Comment;
import com.example.projecthub.comment.service.CommentService;
import com.example.projecthub.task.domain.Task;
import com.example.projecthub.task.service.TaskPermissionService;
import com.example.projecthub.task.service.TaskService;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.user.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

import static org.springframework.http.ResponseEntity.ok;

@RestController
@Validated
@RequestMapping("/api")
public class CommentController {
    private CommentService commentService;
    private UserService userService;
    private TaskService taskService;
    private TaskPermissionService taskPermissionService;

    public CommentController(CommentService commentService, UserService userService, TaskService taskService, TaskPermissionService taskPermissionService) {
        this.commentService = commentService;
        this.userService = userService;
        this.taskService = taskService;
        this.taskPermissionService = taskPermissionService;
    }

    @PostMapping("/tasks/{id}/comment")
    public ResponseEntity<?> createComment(@PathVariable @Positive Long id, Principal principal, @Valid @RequestBody CommentCreateRequest commentCreateRequest) {
        User user = userService.findByEmail(principal.getName());
        Task task = taskService.getTaskForUser(id, user);

        Comment comment = commentService.addComment(task, user, commentCreateRequest.getBody());

        return ok(new CommentResponse(comment));
    }

    @PutMapping("/comments/{id}/edit")
    public ResponseEntity<?> editComment(@PathVariable @Positive Long id, @Valid @RequestBody CommentCreateRequest commentCreateRequest, Principal principal) {
        Comment comment = commentService.getCommentById(id);
        Task task = comment.getTask();
        User user = userService.findByEmail(principal.getName());
        Comment updComment = commentService.updateComment(task, user, comment, commentCreateRequest.getBody());
        return ok(new CommentResponse(updComment));
    }

    @DeleteMapping("/comments/{id}/delete")
    public ResponseEntity<?> deleteComment(@PathVariable @Positive Long id, Principal principal) {
        Comment comment = commentService.getCommentById(id);
        Task task = comment.getTask();
        User user = userService.findByEmail(principal.getName());
        commentService.deleteComment(task, user, comment);

        return ResponseEntity.noContent().build();
    }
}
