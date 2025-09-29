package com.example.projecthub.web.controllers;

import com.example.projecthub.entities.Project;
import com.example.projecthub.entities.Task;
import com.example.projecthub.entities.TaskStatus;
import com.example.projecthub.entities.User;
import com.example.projecthub.services.ProjectService;
import com.example.projecthub.services.TaskService;
import com.example.projecthub.services.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class TaskController {

    private TaskService taskService;
    private ProjectService projectService;
    private UserService userService;

    public TaskController(TaskService taskService, ProjectService projectService, UserService userService) {
        this.taskService = taskService;
        this.projectService = projectService;
        this.userService = userService;
    }

    @GetMapping("/projects/{id}/tasks")
    public String tasks(@PathVariable Long id, Model model) {
        List<Task> tasks = taskService.getAllTasksByProject(id);
        Project project = projectService.getProjectById(id);

        model.addAttribute("project", project);
        model.addAttribute("tasks", tasks);

        return "tasks/tasks";
    }

    @GetMapping("/projects/{id}/tasks/new")
    public String createTask(@PathVariable Long id, Model model) {
        Project project = projectService.getProjectById(id);
        model.addAttribute("project", project);
        model.addAttribute("task", new Task());
        return "tasks/task_form";
    }

    @PostMapping("/projects/{id}/tasks")
    public String saveTask(@PathVariable Long id,
                           @RequestParam String title,
                           @RequestParam String description,
                           @RequestParam Integer estimateMinutes,
                           @RequestParam LocalDate dueDate,
                           @RequestParam String assigneeEmail,
                           Principal principal) {
        User assignee = userService.findByEmail(assigneeEmail);
        Project project = projectService.getProjectById(id);
        User user = userService.findByEmail(principal.getName());
        taskService.createTask(project, title, description, estimateMinutes, dueDate, assignee, user);

        return "redirect:/projects/" + id + "/tasks";
    }

    @GetMapping("/tasks/{id}")
    public String showTask(@PathVariable Long id, Model model) {
        Task task = taskService.getTaskById(id);
        model.addAttribute("task", task);
        model.addAttribute("project", task.getProject());

        return "tasks/task_view";
    }

    @GetMapping("/tasks/{id}/edit")
    public String editTaskUser(@PathVariable Long id, Model model) {
        Task task = taskService.getTaskById(id);
        model.addAttribute("task", task);
        model.addAttribute("project", task.getProject());

        return "tasks/task_update_user";
    }

    @PostMapping("/tasks/{id}/update-user")
    public String updateTask(@PathVariable Long id,
                             @RequestParam TaskStatus status,
                             @RequestParam Integer timeSpentMinutes,
                             @RequestParam Integer progressPercent) {
        Task task = taskService.updateTaskByUser(id, status, timeSpentMinutes, progressPercent);

        return "redirect:/projects/" + task.getProject().getId() + "/tasks";
    }

    @GetMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Long id) {
        Task task = taskService.getTaskById(id);
        taskService.deleteTask(id);
        return "redirect:/projects/" + task.getProject().getId() + "/tasks";
    }
}
