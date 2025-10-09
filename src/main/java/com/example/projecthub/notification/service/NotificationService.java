package com.example.projecthub.notification.service;

import com.example.projecthub.notification.domain.Notification;
import com.example.projecthub.notification.domain.NotificationType;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.notification.repository.NotificationRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private NotificationRepository notificationRepository;
    private ObjectMapper objectMapper;

    public NotificationService(NotificationRepository notificationRepository, ObjectMapper objectMapper) {
        this.notificationRepository = notificationRepository;
        this.objectMapper = objectMapper;
    }

    public void send(User user, NotificationType type, Object payload) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        try {
            notification.setPayload(payload instanceof String ? (String) payload : objectMapper.writeValueAsString(payload));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize payload", e);
        }
        notificationRepository.save(notification);
    }

    public void sendTaskAssigned(User user, Object payload) {
        send(user, NotificationType.TASK_ASSIGNED, payload);
    }

    public void sendCommentNotification(User user, Object payload) {
        send(user, NotificationType.COMMENT, payload);
    }

    public void sendProjectInviteNotification(User user, Object payload) {
        send(user, NotificationType.PROJECT_INVITE, payload);
    }

    public void sendSystemNotification(User user, Object payload) {
        send(user, NotificationType.SYSTEM, payload);
    }

}
