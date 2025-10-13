package com.example.projecthub.tag.api;

import com.example.projecthub.tag.api.request.TagCreateRequest;
import com.example.projecthub.tag.api.response.TagResponse;
import com.example.projecthub.tag.domain.Tag;
import com.example.projecthub.tag.service.TagService;
import com.example.projecthub.task.domain.Task;
import com.example.projecthub.task.service.TaskService;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.user.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

import static org.springframework.http.ResponseEntity.ok;

@RestController
@Validated
@RequestMapping("/api")
public class TagController {

    private TaskService taskService;
    private TagService tagService;
    private UserService userService;

    public TagController(TaskService taskService, TagService tagService, UserService userService) {
        this.taskService = taskService;
        this.tagService = tagService;
        this.userService = userService;
    }

    @GetMapping("/tags")
    public ResponseEntity<?> getAllTags() {
        var tags = tagService.getAllTags();
        return ok(tags.stream().map(TagResponse::new).toList());
    }

    @PostMapping("/tasks/{id}/tags")
    public ResponseEntity<?> createTag(@PathVariable @Positive Long id, @Valid @RequestBody TagCreateRequest tagCreateRequest, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        Task task = taskService.getTaskForUser(id, user);

        Tag newTag = tagService.createTag(user, task, tagCreateRequest.getName(), tagCreateRequest.getSlug(), tagCreateRequest.getColorHex());

        return ok(new TagResponse(newTag));
    }

    @PostMapping("/tasks/{taskId}/tags/{tagId}")
    public ResponseEntity<?> addTagToTask(@PathVariable @Positive Long taskId, @PathVariable @Positive Long tagId, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        Tag tag = tagService.getTagById(tagId);
        Task task = taskService.getTaskForUser(taskId, user);

        Tag attached = tagService.attachTag(user, task, tag);

        return ok(new TagResponse(attached));
    }

    @PutMapping("/tasks/{taskId}/tags/{tagId}/edit")
    public ResponseEntity<?> editTaskTag(@PathVariable @Positive Long taskId, @PathVariable @Positive Long tagId, @Valid @RequestBody TagCreateRequest tagCreateRequest, Principal principal) {
        Tag tag = tagService.getTagById(tagId);
        User user = userService.findByEmail(principal.getName());
        Task task = taskService.getTaskForUser(taskId, user);

        Tag updatedTag = tagService.updateTag(user, task, tag, tagCreateRequest.getName(), tagCreateRequest.getSlug(), tagCreateRequest.getColorHex());

        return ok(new TagResponse(updatedTag));
    }

    @DeleteMapping("/tasks/{taskId}/tags/{tagId}/delete")
    public ResponseEntity<?> deleteTaskTag(@PathVariable @Positive Long taskId, @PathVariable @Positive Long tagId, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        Task task = taskService.getTaskForUser(taskId, user);

        tagService.deleteTagById(user, task, tagId);

        return ResponseEntity.noContent().build();
    }
}
