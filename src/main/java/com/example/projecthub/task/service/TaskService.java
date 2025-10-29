package com.example.projecthub.task.service;

import com.example.projecthub.project.domain.Project;
import com.example.projecthub.projectmember.service.ProjectMemberService;
import com.example.projecthub.task.repository.TaskRepository;
import com.example.projecthub.notification.service.NotificationService;
import com.example.projecthub.task.api.response.TaskResponse;
import com.example.projecthub.task.domain.Task;
import com.example.projecthub.task.domain.TaskPriority;
import com.example.projecthub.task.domain.TaskStatus;
import com.example.projecthub.user.domain.User;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class TaskService {

    private final NotificationService notificationService;
    private TaskRepository taskRepository;
    private TaskHistoryService taskHistoryService;
    private ObjectMapper objectMapper;
    private final ProjectMemberService projectMemberService;
    private final TaskPermissionService taskPermissionService;

    public TaskService(TaskRepository taskRepository, TaskHistoryService taskHistoryService, ObjectMapper objectMapper, NotificationService notificationService, ProjectMemberService projectMemberService, TaskPermissionService taskPermissionService) {
        this.taskRepository = taskRepository;
        this.taskHistoryService = taskHistoryService;
        this.objectMapper = objectMapper;
        this.notificationService = notificationService;
        this.projectMemberService = projectMemberService;
        this.taskPermissionService = taskPermissionService;
    }

    @Transactional
    public Task createTask(Project project, String title, String description, Integer estimateMinutes, LocalDate deadline, User assignee, User reporter) {
        taskPermissionService.assertCanCreateTask(project, reporter);

        if (assignee != null && !projectMemberService.isProjectMember(project, assignee)) {
            throw new IllegalArgumentException("Assignee is not a project member");
        }

        Task task = new Task();

        task.setProject(project);

        String nextKey = generateTaskKey(project);
        task.setKey(nextKey);

        task.setTitle(title);
        task.setDescription(description);
        task.setEstimateMinutes(estimateMinutes);
        task.setDueDate(deadline);
        task.setAssignee(assignee);
        task.setReporter(reporter);
        task.setCreatedBy(reporter);

        Task savedTask = taskRepository.save(task);

        notificationService.sendTaskAssigned(assignee, Map.of(
                "event", "TASK_ASSIGNED",
                "taskId", savedTask.getId(),
                "taskKey", savedTask.getKey(),
                "projectId", project.getId(),
                "projectKey", project.getProjectKey(),
                "title", savedTask.getTitle(),
                "by", reporter.getId()
        ));

        try {
            TaskResponse dto = new TaskResponse(savedTask);
            String json = objectMapper.writeValueAsString(dto);

            taskHistoryService.saveTask(task, reporter, "CREATE_TASK", null, json, "Task created");
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize task", e);
        }

        return savedTask;
    }

    private String generateTaskKey(Project project) {
        int count = taskRepository.countByProject(project);
        return project.getProjectKey() + "-" + (count + 1);
    }

    @Transactional
    public Task updateTaskByUser(User user, Long id, TaskStatus status, Integer timeSpentMinutes, Integer progressPercent) {
        Task task = taskRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Task not found"));

        taskPermissionService.assertCanEditTaskAsUser(task, user);

        try {
            TaskResponse oldDto = new TaskResponse(task);
            String oldJson = objectMapper.writeValueAsString(oldDto);

            task.setStatus(status);
            task.setTimeSpentMinutes(timeSpentMinutes);
            task.setProgressPercent(progressPercent);

            Task savedTask = taskRepository.save(task);

            TaskResponse dto = new TaskResponse(savedTask);
            String json = objectMapper.writeValueAsString(dto);

            taskHistoryService.saveTask(task, user, "UPDATE_BY_USER", oldJson, json, "Task updated by user");

            return savedTask;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize task", e);
        }

    }

    @Transactional
    public Task updateByManager(User user, Long id, String title, String description, Integer estimateMinutes, LocalDate deadline, TaskPriority priority, User assignee) {
        Task task = taskRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Task not found"));

        taskPermissionService.assertManager(task, user);

        if (assignee != null && !projectMemberService.isProjectMember(task.getProject(), assignee)) {
            throw new IllegalArgumentException("Assignee is not a project member");
        }

        Long oldAssigneeId = task.getAssignee() != null ? task.getAssignee().getId() : null;

        Project project = task.getProject();

        try {
            TaskResponse oldDto = new TaskResponse(task);
            String oldJson = objectMapper.writeValueAsString(oldDto);

            task.setTitle(title);
            task.setDescription(description);
            task.setEstimateMinutes(estimateMinutes);
            task.setDueDate(deadline);
            task.setPriority(priority);
            task.setAssignee(assignee);

            Task savedTask = taskRepository.save(task);

            Long newAssigneeId = savedTask.getAssignee() != null ? savedTask.getAssignee().getId() : null;

            boolean assigneeChanged = !Objects.equals(oldAssigneeId, newAssigneeId);

            if (assigneeChanged && newAssigneeId != null) {
                notificationService.sendTaskAssigned(assignee, Map.of(
                        "event", "TASK_ASSIGNED",
                        "taskId", savedTask.getId(),
                        "taskKey", savedTask.getKey(),
                        "projectId", project.getId(),
                        "projectKey", project.getProjectKey(),
                        "title", savedTask.getTitle(),
                        "by", user.getId()
                ));
            }

            TaskResponse dto = new TaskResponse(savedTask);
            String json = objectMapper.writeValueAsString(dto);

            taskHistoryService.saveTask(task, user, "UPDATE_BY_MANAGER", oldJson, json, "Task updated by manager");

            return savedTask;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize task", e);
        }
    }

    @Transactional
    public void deleteTask(User user, Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));

        taskPermissionService.assertCanDeleteTask(task, user);

        try {
            TaskResponse dto = new TaskResponse(task);
            String json = objectMapper.writeValueAsString(dto);

            if (task.getAssignee() != null) {
                notificationService.sendSystemNotification(task.getAssignee(), Map.of(
                        "event", "TASK_DELETED",
                        "taskId", task.getId(),
                        "taskKey", task.getKey(),
                        "by", user.getId()
                ));
            }

            taskHistoryService.saveTask(task, user, "DELETE_TASK", json, null, "Task deleted");

            task.setDeletedAt(LocalDateTime.now());
            taskRepository.save(task);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize task", e);
        }
    }

    public List<Task> getAllTasksByProject(Project project, User user) {
        projectMemberService.assertProjectMembership(project, user);

        return taskRepository.findByProjectId(project.getId());
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Task not found"));
    }

    public Task getTaskForUser(Long id, User user) {
        Task task = getTaskById(id);
        taskPermissionService.assertCanViewTask(task, user);

        return task;
    }

    public List<TaskResponse> searchTasks(String q) {
        if (q == null || q.isEmpty()) {
            return Collections.emptyList();
        }

        List<Task> found = taskRepository.searchByPlainQuery(q.trim());

        return found.stream().map(TaskResponse::new).toList();
    }
}
