package com.example.projecthub.task.api;

import com.example.projecthub.comment.domain.Comment;
import com.example.projecthub.comment.service.CommentService;
import com.example.projecthub.project.domain.Project;
import com.example.projecthub.project.service.ProjectService;
import com.example.projecthub.task.api.request.ManagerTaskUpdateRequest;
import com.example.projecthub.task.api.request.TaskCreateRequest;
import com.example.projecthub.task.api.request.UserTaskUpdateRequest;
import com.example.projecthub.task.api.response.TaskResponse;
import com.example.projecthub.task.domain.Task;
import com.example.projecthub.task.service.TaskService;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.user.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.security.Principal;
import java.util.List;

import static org.springframework.http.ResponseEntity.ok;

@Validated
@RestController
@RequestMapping("/api")
public class TaskController {

    private final CommentService commentService;
    private TaskService taskService;
    private ProjectService projectService;
    private UserService userService;

    public TaskController(TaskService taskService, ProjectService projectService, UserService userService, CommentService commentService) {
        this.taskService = taskService;
        this.projectService = projectService;
        this.userService = userService;
        this.commentService = commentService;
    }

    @GetMapping("/projects/{id}/tasks")
    public ResponseEntity<?> tasks(@PathVariable @Positive Long id, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        Project project = projectService.getProjectById(id);

        List<Task> tasks = taskService.getAllTasksByProject(project, user);

        return ok(tasks.stream().map(TaskResponse::new).toList());
    }

    @PostMapping("/projects/{id}/tasks")
    public ResponseEntity<?> saveTask(@PathVariable @Positive Long id,
                           @Valid @RequestBody TaskCreateRequest taskCreateRequest,
                           Principal principal) {
        User assignee = userService.findByEmail(taskCreateRequest.getAssigneeEmail());
        User user = userService.findByEmail(principal.getName());
        Project project = projectService.getProjectForUser(id, user);
        Task newTask = taskService.createTask(project, taskCreateRequest.getTitle(), taskCreateRequest.getDescription(), taskCreateRequest.getEstimateMinutes(), taskCreateRequest.getDueDate(), assignee, user);

        URI location = ServletUriComponentsBuilder.fromCurrentContextPath().path("/api/tasks/{id}").buildAndExpand(newTask.getId()).toUri();

        return ResponseEntity.created(location).body(new TaskResponse(newTask));
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<?> showTask(@PathVariable @Positive Long id, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        Task task = taskService.getTaskForUser(id, user);
        List<Comment> comments = commentService.getComments(task);

        return ok(new TaskResponse(task, comments));
    }

    @PutMapping("/tasks/{id}/update-user")
    public ResponseEntity<?> updateTask(@PathVariable @Positive Long id,
                             @Valid @RequestBody UserTaskUpdateRequest userTaskUpdateRequest,
                             Principal principal) {
        User user = userService.findByEmail(principal.getName());
        Task task = taskService.updateTaskByUser(user, id, userTaskUpdateRequest.getStatus(), userTaskUpdateRequest.getTimeSpentMinutes(), userTaskUpdateRequest.getProgressPercent());

        return ok(new TaskResponse(task));
    }

    @PutMapping("/tasks/{id}/update-manager")
    public ResponseEntity<?> updateTask(@PathVariable @Positive Long id,
                                        @Valid @RequestBody ManagerTaskUpdateRequest managerTaskUpdateRequest,
                                        Principal principal) {
        User user = userService.findByEmail(principal.getName());

        User assignee = userService.findByEmail(managerTaskUpdateRequest.getAssigneeEmail());

        Task task = taskService.updateByManager(user, id,
                managerTaskUpdateRequest.getTitle(),
                managerTaskUpdateRequest.getDescription(),
                managerTaskUpdateRequest.getEstimateMinutes(),
                managerTaskUpdateRequest.getDeadline(),
                managerTaskUpdateRequest.getPriority(),
                assignee);

        return ok(new TaskResponse(task));
    }

    @DeleteMapping("/tasks/{id}/delete")
    public ResponseEntity<?> deleteTask(@PathVariable @Positive Long id, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        taskService.deleteTask(user, id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tasks/search")
    public ResponseEntity<?> searchTasks(@RequestParam(name = "q") String q, Principal principal) {
        List<TaskResponse> result = taskService.searchTasks(q);
        return ok(result);
    }
}
