package com.example.projecthub.services;

import com.example.projecthub.entities.*;
import com.example.projecthub.repositories.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    private TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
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

        return taskRepository.save(task);
    }

    private String generateTaskKey(Project project) {
        int count = taskRepository.countByProject(project);
        return project.getProjectKey() + "-" + (count + 1);
    }


    public Task updateTaskByUser(Long id, TaskStatus status, Integer timeSpentMinutes, Integer progressPercent) {
        Task task = taskRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Task not found"));

        task.setStatus(status);
        task.setTimeSpentMinutes(timeSpentMinutes);
        task.setProgressPercent(progressPercent);

        return taskRepository.save(task);
    }

    public Task updateByManager(Long id, String title, String description, Integer estimateMinutes, LocalDate deadline, TaskPriority priority, User assignee) {
        Task task = taskRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Task not found"));

        task.setTitle(title);
        task.setDescription(description);
        task.setEstimateMinutes(estimateMinutes);
        task.setDueDate(deadline);
        task.setPriority(priority);
        task.setAssignee(assignee);

        return taskRepository.save(task);
    }

    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }

    public List<Task> getAllTasksByProject(Long projectId) {
        return taskRepository.findByProjectId(projectId);
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Task not found"));
    }
}
