package com.example.projecthub.services;

import com.example.projecthub.entities.Tag;
import com.example.projecthub.entities.Task;
import com.example.projecthub.entities.User;
import com.example.projecthub.repositories.TagRepository;
import com.example.projecthub.web.dto.TagDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class TagService {

    private final NotificationService notificationService;
    private TagRepository tagRepository;
    private ObjectMapper objectMapper;
    private TaskHistoryService taskHistoryService;

    public TagService(TagRepository tagRepository, ObjectMapper objectMapper, TaskHistoryService taskHistoryService, NotificationService notificationService) {
        this.tagRepository = tagRepository;
        this.objectMapper = objectMapper;
        this.taskHistoryService = taskHistoryService;
        this.notificationService = notificationService;
    }

    public Tag getTagById(Long id) {
        return tagRepository.findById(id).get();
    }

    @Transactional
    public void updateTag(User user, Task task, Tag tag, String name, String slug, String colorHex) {

        try {
            TagDTO oldDto = new TagDTO(tag);
            String oldJson = objectMapper.writeValueAsString(oldDto);

            tag.setName(name);
            tag.setSlug(slug);
            tag.setColorHex(colorHex);

            Tag savedTag = tagRepository.save(tag);

            TagDTO dto = new TagDTO(savedTag);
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

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize dto", e);
        }
    }

    @Transactional
    public void deleteTagById(User user, Task task, Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tag not found with id: " + id));
        try {
            TagDTO dto = new TagDTO(tag);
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
    public void createTag(User user, Task task, String name, String slug, String colorHex) {
        Tag tag = new Tag();
        tag.setName(name);
        tag.setSlug(slug);
        tag.setColorHex(colorHex);
        tag.addTask(task);

        Tag savedTag = tagRepository.save(tag);

        try {
            TagDTO dto = new TagDTO(savedTag);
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
    }
}
