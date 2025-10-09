package com.example.projecthub.task.api;

import com.example.projecthub.comment.domain.Comment;
import com.example.projecthub.comment.service.CommentService;
import com.example.projecthub.project.domain.Project;
import com.example.projecthub.project.service.ProjectService;
import com.example.projecthub.tag.domain.Tag;
import com.example.projecthub.tag.service.TagService;
import com.example.projecthub.task.domain.Task;
import com.example.projecthub.task.domain.TaskStatus;
import com.example.projecthub.task.service.TaskService;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.user.service.UserService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Validated
@Controller
public class TaskController {

    private final CommentService commentService;
    private final TagService tagService;
    private TaskService taskService;
    private ProjectService projectService;
    private UserService userService;

    public TaskController(TaskService taskService, ProjectService projectService, UserService userService, CommentService commentService, TagService tagService) {
        this.taskService = taskService;
        this.projectService = projectService;
        this.userService = userService;
        this.commentService = commentService;
        this.tagService = tagService;
    }

    @GetMapping("/projects/{id}/tasks")
    public String tasks(@PathVariable @Positive Long id, Model model) {
        List<Task> tasks = taskService.getAllTasksByProject(id);
        Project project = projectService.getProjectById(id);

        model.addAttribute("project", project);
        model.addAttribute("tasks", tasks);

        return "tasks/tasks";
    }

    @GetMapping("/projects/{id}/tasks/new")
    public String createTask(@PathVariable @Positive Long id, Model model) {
        Project project = projectService.getProjectById(id);
        model.addAttribute("project", project);
        model.addAttribute("task", new Task());
        return "tasks/task_form";
    }

    @PostMapping("/projects/{id}/tasks")
    public String saveTask(@PathVariable @Positive Long id,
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
    public String showTask(@PathVariable @Positive Long id, Model model, Principal principal) {
        Task task = taskService.getTaskById(id);
        List<Comment> comments = commentService.getComments(task);
        model.addAttribute("task", task);
        model.addAttribute("project", task.getProject());
        model.addAttribute("comments", comments);
        model.addAttribute("currentUser", userService.findByEmail(principal.getName()));

        return "tasks/task_view";
    }

    @GetMapping("/tasks/{id}/edit")
    public String editTaskUser(@PathVariable @Positive Long id, Model model) {
        Task task = taskService.getTaskById(id);
        model.addAttribute("task", task);
        model.addAttribute("project", task.getProject());

        return "tasks/task_update_user";
    }

    @PostMapping("/tasks/{id}/update-user")
    public String updateTask(@PathVariable @Positive Long id,
                             @RequestParam TaskStatus status,
                             @RequestParam Integer timeSpentMinutes,
                             @RequestParam @Min(0) @Max(100) Integer progressPercent,
                             Principal principal) {
        User user = userService.findByEmail(principal.getName());
        Task task = taskService.updateTaskByUser(user, id, status, timeSpentMinutes, progressPercent);

        return "redirect:/projects/" + task.getProject().getId() + "/tasks";
    }

    @GetMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable @Positive Long id, Principal principal) {
        Task task = taskService.getTaskById(id);
        User user = userService.findByEmail(principal.getName());
        taskService.deleteTask(user, id);
        return "redirect:/projects/" + task.getProject().getId() + "/tasks";
    }

    @PostMapping("/tasks/{id}/comments")
    public String addComment(@PathVariable @Positive Long id, @RequestParam String body, Principal principal) {
        Task task = taskService.getTaskById(id);
        User user = userService.findByEmail(principal.getName());
        commentService.addComment(task, user, body);

        return "redirect:/tasks/" + task.getId();
    }

    @GetMapping("/comments/{id}/edit")
    public String editComment(@PathVariable @Positive Long id, Model model) {
        Comment comment = commentService.getCommentById(id);

        model.addAttribute("comment", comment);
        return "tasks/comment-edit";
    }

    @PostMapping("/comments/{id}/edit")
    public String editComment(@PathVariable @Positive Long id, @RequestParam String body, Principal principal) {
        Comment comment = commentService.getCommentById(id);
        Task task = comment.getTask();
        User user = userService.findByEmail(principal.getName());
        commentService.updateComment(task, user, comment, body);
        return "redirect:/tasks/" + comment.getTask().getId();
    }

    @PostMapping("/comments/{id}/delete")
    public String deleteComment(@PathVariable @Positive Long id, Principal principal) {
        Comment comment = commentService.getCommentById(id);
        Task task = comment.getTask();
        User user = userService.findByEmail(principal.getName());
        commentService.deleteComment(task, user, comment);

        return "redirect:/tasks/" + comment.getTask().getId();
    }

    @GetMapping("/tasks/{id}/tags")
    public String taskTags(@PathVariable @Positive Long id, Model model) {
        Task task = taskService.getTaskById(id);
        Set<Tag> tags = task.getTags();
        model.addAttribute("task", task);
        model.addAttribute("tags", tags);

        return "tags/task-tags";
    }

    @GetMapping("/tasks/{taskId}/tags/{tagId}/edit")
    public String editTaskTag(@PathVariable @Positive Long taskId, @PathVariable @Positive Long tagId, Model model) {
        Task task = taskService.getTaskById(taskId);
        Tag tag = tagService.getTagById(tagId);

        model.addAttribute("task", task);
        model.addAttribute("tag", tag);
        model.addAttribute("name", tag.getName());
        model.addAttribute("slug", tag.getSlug());
        model.addAttribute("colorHex", tag.getColorHex());

        return "tags/tag-edit";
    }

    @PostMapping("/tasks/{taskId}/tags/{tagId}/edit")
    public String editTaskTag(@PathVariable @Positive Long taskId, @PathVariable @Positive Long tagId, @RequestParam String name, @RequestParam String slug, @RequestParam String colorHex, Principal principal) {
        Task task = taskService.getTaskById(taskId);
        Tag tag = tagService.getTagById(tagId);
        User user = userService.findByEmail(principal.getName());

        tagService.updateTag(user, task, tag, name, slug, colorHex);

        return "redirect:/tasks/" + taskId + "/tags";
    }

    @PostMapping("/tasks/{taskId}/tags/{tagId}/delete")
    public String deleteTaskTag(@PathVariable @Positive Long taskId, @PathVariable @Positive Long tagId, Principal principal) {
        Task task = taskService.getTaskById(taskId);
        User user = userService.findByEmail(principal.getName());

        tagService.deleteTagById(user, task, tagId);
        return "redirect:/tasks/" + taskId + "/tags";
    }

    @PostMapping("/tasks/{id}/tags/add")
    public String addTagToTask(@PathVariable @Positive Long id, @RequestParam String name, @RequestParam String slug, @RequestParam String colorHex, Principal principal) {
        Task task = taskService.getTaskById(id);
        User user = userService.findByEmail(principal.getName());
        tagService.createTag(user, task, name, slug, colorHex);

        return "redirect:/tasks/" + id + "/tags";
    }
}
