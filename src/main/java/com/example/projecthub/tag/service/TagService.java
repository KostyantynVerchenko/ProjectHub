package com.example.projecthub.tag.service;

import com.example.projecthub.notification.service.NotificationService;
import com.example.projecthub.tag.domain.Tag;
import com.example.projecthub.task.domain.Task;
import com.example.projecthub.task.service.TaskPermissionService;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.tag.repository.TagRepository;
import com.example.projecthub.tag.api.response.TagResponse;
import com.example.projecthub.task.service.TaskHistoryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class TagService {

    private final NotificationService notificationService;
    private TagRepository tagRepository;
    private ObjectMapper objectMapper;
    private TaskHistoryService taskHistoryService;
    private final TaskPermissionService taskPermissionService;

    public TagService(TagRepository tagRepository, ObjectMapper objectMapper, TaskHistoryService taskHistoryService, NotificationService notificationService, TaskPermissionService taskPermissionService) {
        this.tagRepository = tagRepository;
        this.objectMapper = objectMapper;
        this.taskHistoryService = taskHistoryService;
        this.notificationService = notificationService;
        this.taskPermissionService = taskPermissionService;
    }

    public Tag getTagById(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tag not found"));
    }

    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }

    @Transactional
    public Tag updateTag(User user, Task task, Tag tag, String name, String slug, String colorHex) {
        taskPermissionService.assertCanParticipate(task, user);

        try {
            TagResponse oldDto = new TagResponse(tag);
            String oldJson = objectMapper.writeValueAsString(oldDto);

            tag.setName(name);
            tag.setSlug(slug);
            tag.setColorHex(colorHex);

            Tag savedTag = tagRepository.save(tag);

            TagResponse dto = new TagResponse(savedTag);
            String json = objectMapper.writeValueAsString(dto);

            taskHistoryService.saveTask(task, user, "UPDATE_TAG", oldJson, json, "Tag updated by user: " + user.getFirstName() + " " + user.getLastName());

            if (task.getAssignee() != null) {
                notificationService.sendSystemNotification(task.getAssignee(), Map.of(
                        "event", "TAG_UPDATED",
                        "taskId", task.getId(),
                        "taskKey", task.getKey(),
                        "tagId", savedTag.getId(),
                        "name", savedTag.getName()
                ));
            }
            return savedTag;

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize dto", e);
        }
    }

    @Transactional
    public void deleteTagById(User user, Task task, Long id) {
        taskPermissionService.assertCanParticipate(task, user);

        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tag not found with id: " + id));
        try {
            TagResponse dto = new TagResponse(tag);
            String json = objectMapper.writeValueAsString(dto);

            taskHistoryService.saveTask(task, user, "DELETE_TAG", json, null, "Tag deleted by user: " + user.getFirstName() + " " + user.getLastName());

            tagRepository.deleteById(id);

            if (task.getAssignee() != null) {
                notificationService.sendSystemNotification(task.getAssignee(), Map.of(
                        "event", "TAG_DELETED",
                        "taskId", task.getId(),
                        "taskKey", task.getKey(),
                        "tagId", id,
                        "name", dto.getName()
                ));
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize dto", e);
        }
    }

    @Transactional
    public Tag createTag(User user, Task task, String name, String slug, String colorHex) {
        taskPermissionService.assertCanParticipate(task, user);

        Tag tag = new Tag();
        tag.setName(name);
        tag.setSlug(slug);
        tag.setColorHex(colorHex);
        tag.addTask(task);

        Tag savedTag = tagRepository.save(tag);

        try {
            TagResponse dto = new TagResponse(savedTag);
            String json = objectMapper.writeValueAsString(dto);

            taskHistoryService.saveTask(task, user, "CREATE_TAG", null, json, "Tag created by user: " + user.getFirstName() + " " + user.getLastName());

            if (task.getAssignee() != null) {
                notificationService.sendSystemNotification(task.getAssignee(), Map.of(
                        "event", "TAG_CREATED",
                        "taskId", task.getId(),
                        "taskKey", task.getKey(),
                        "tagId", savedTag.getId(),
                        "name", savedTag.getName()
                ));
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize dto", e);
        }
        return savedTag;
    }

    public Tag attachTag(User user, Task task, Tag tag) {
        taskPermissionService.assertCanParticipate(task, user);

        if (task.getTags() != null && task.getTags().contains(tag)) {
            return tag;
        }

        tag.addTask(task);
        Tag savedTag = tagRepository.save(tag);

        try {
            TagResponse dto = new TagResponse(savedTag);
            String json = objectMapper.writeValueAsString(dto);

            taskHistoryService.saveTask(task, user, "ATTACH_TAG", null, json, "Tag attached by user: " + user.getFirstName() + " " + user.getLastName());

            if (task.getAssignee() != null) {
                notificationService.sendSystemNotification(task.getAssignee(), Map.of(
                        "event", "TAG_ATTACHED",
                        "taskId", task.getId(),
                        "taskKey", task.getKey(),
                        "tagId", savedTag.getId(),
                        "name", savedTag.getName()
                ));
            }
            return savedTag;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize dto", e);
        }
    }
}
