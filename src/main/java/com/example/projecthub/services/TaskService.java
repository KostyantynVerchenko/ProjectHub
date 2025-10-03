package com.example.projecthub.services;

import com.example.projecthub.entities.*;
import com.example.projecthub.repositories.TaskRepository;
import com.example.projecthub.web.dto.TaskDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    private TaskRepository taskRepository;
    private TaskHistoryService taskHistoryService;
    private ObjectMapper objectMapper;
    private EntityManager entityManager;

    public TaskService(TaskRepository taskRepository, TaskHistoryService taskHistoryService, ObjectMapper objectMapper, EntityManager entityManager) {
        this.taskRepository = taskRepository;
        this.taskHistoryService = taskHistoryService;
        this.objectMapper = objectMapper;
        this.entityManager = entityManager;
    }

    public Task createTask(Project project, String title, String description, Integer estimateMinutes, LocalDate deadline, User assignee, User reporter) {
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

        try {
            TaskDTO dto = new TaskDTO(savedTask);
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


    public Task updateTaskByUser(User user, Long id, TaskStatus status, Integer timeSpentMinutes, Integer progressPercent) {
        Task task = taskRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Task not found"));
        try {
            TaskDTO oldDto = new TaskDTO(task);
            String oldJson = objectMapper.writeValueAsString(oldDto);

            task.setStatus(status);
            task.setTimeSpentMinutes(timeSpentMinutes);
            task.setProgressPercent(progressPercent);

            Task savedTask = taskRepository.save(task);

            TaskDTO dto = new TaskDTO(savedTask);
            String json = objectMapper.writeValueAsString(dto);

            taskHistoryService.saveTask(task, user, "UPDATE_BY_USER", oldJson, json, "Task updated by user");

            return savedTask;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize task", e);
        }

    }

    public Task updateByManager(User user, Long id, String title, String description, Integer estimateMinutes, LocalDate deadline, TaskPriority priority, User assignee) {
        Task task = taskRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Task not found"));

        try {
            TaskDTO oldDto = new TaskDTO(task);
            String oldJson = objectMapper.writeValueAsString(oldDto);

            task.setTitle(title);
            task.setDescription(description);
            task.setEstimateMinutes(estimateMinutes);
            task.setDueDate(deadline);
            task.setPriority(priority);
            task.setAssignee(assignee);

            Task savedTask = taskRepository.save(task);

            TaskDTO dto = new TaskDTO(savedTask);
            String json = objectMapper.writeValueAsString(dto);

            taskHistoryService.saveTask(task, user, "UPDATE_BY_MANAGER", oldJson, json, "Task updated by manage");

            return savedTask;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize task", e);
        }
    }

    public void deleteTask(User user, Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));
        try {
            TaskDTO dto = new TaskDTO(task);
            String json = objectMapper.writeValueAsString(dto);

            entityManager.detach(task);

            taskHistoryService.saveTask(task, user, "DELETE_TASK", json, null, "Task deleted");

            taskRepository.delete(task);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize task", e);
        }
    }

    public List<Task> getAllTasksByProject(Long projectId) {
        return taskRepository.findByProjectId(projectId);
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Task not found"));
    }
}
