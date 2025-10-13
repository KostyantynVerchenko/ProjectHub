package com.example.projecthub.project.service;

import com.example.projecthub.project.api.request.ProjectUpdateRequest;
import com.example.projecthub.project.domain.Project;
import com.example.projecthub.project.domain.ProjectStatus;
import com.example.projecthub.projectmember.service.ProjectMemberService;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.project.repository.ProjectRepository;
import com.example.projecthub.notification.service.NotificationService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final NotificationService notificationService;
    private final ProjectMemberService projectMemberService;

    public ProjectService(ProjectRepository projectRepository, NotificationService notificationService, ProjectMemberService projectMemberService) {
        this.projectRepository = projectRepository;
        this.notificationService = notificationService;
        this.projectMemberService = projectMemberService;
    }

    public List<Project> getAllProjectsByUserId(Long id) {
        return this.projectRepository.findByCreatedById(id);
    }

    public Project getProjectById(Long id) {
        return this.projectRepository.findById(id).
                orElseThrow(() -> new IllegalArgumentException("Project not found"));
    }

    public Project getProjectForUser(Long id, User user) {
        Project project = getProjectById(id);
        projectMemberService.assertProjectMembership(project, user);

        return project;
    }

    public Project createProject(String projectKey,
                                 String name,
                                 String description,
                                 ProjectStatus status,
                                 String visibility,
                                 LocalDate startDate,
                                 LocalDate endDate,
                                 Map<String, Object> metadata,
                                 User user) {
        if (this.projectRepository.existsProjectByProjectKey(projectKey)) {
            throw new IllegalArgumentException("Project already exists");
        }

        Project project = new Project();
        project.setProjectKey(projectKey);
        project.setName(name);
        project.setDescription(description);
        project.setStatus(status);
        project.setVisibility(visibility);
        project.setStartDate(startDate);
        project.setEndDate(endDate);
        project.setMetadata(metadata);
        project.setCreatedBy(user);
        project.setLead(user);

        this.projectRepository.save(project);
        this.projectMemberService.registerOwner(project, user);

        notificationService.sendSystemNotification(user, Map.of(
                "event", "PROJECT_CREATED",
                "projectId", project.getId(),
                "projectKey", project.getProjectKey(),
                "name", project.getName()
        ));

        return project;
    }

    @Transactional
    public Project updateProject(Long id, ProjectUpdateRequest projectUpdateRequest, User user) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        projectMemberService.assertManagerPrivileges(project, user);

        String oldName = project.getName();
        String oldDescription = project.getDescription();
        ProjectStatus oldStatus = project.getStatus();
        String oldVisibility = project.getVisibility();
        LocalDate oldStartDate = project.getStartDate();
        LocalDate oldEndDate = project.getEndDate();
        Map<String, Object> oldMetadata = project.getMetadata() != null ? new LinkedHashMap<>(project.getMetadata()) : null;

        project.setName(projectUpdateRequest.getName());
        project.setDescription(projectUpdateRequest.getDescription());
        project.setStatus(projectUpdateRequest.getStatus());
        project.setVisibility(projectUpdateRequest.getVisibility());
        project.setStartDate(projectUpdateRequest.getStartDate());
        project.setEndDate(projectUpdateRequest.getEndDate());
        project.setMetadata(projectUpdateRequest.getMetadata());

        Project savedProject = projectRepository.save(project);

        Map<String, Object> changes = new LinkedHashMap<>();
        if (!Objects.equals(oldName, savedProject.getName())) {
            changes.put("name", Arrays.asList(oldName, savedProject.getName()));
        }
        if (!Objects.equals(oldDescription, savedProject.getDescription())) {
            changes.put("description", Arrays.asList(oldDescription, savedProject.getDescription()));
        }
        if (!Objects.equals(oldStatus, savedProject.getStatus())) {
            changes.put("status", Arrays.asList(oldStatus, savedProject.getStatus()));
        }
        if (!Objects.equals(oldVisibility, savedProject.getVisibility())) {
            changes.put("visibility", Arrays.asList(oldVisibility, savedProject.getVisibility()));
        }
        if (!Objects.equals(oldStartDate, savedProject.getStartDate())) {
            changes.put("startDate", Arrays.asList(oldStartDate, savedProject.getStartDate()));
        }
        if (!Objects.equals(oldEndDate, savedProject.getEndDate())) {
            changes.put("endDate", Arrays.asList(oldEndDate, savedProject.getEndDate()));
        }
        if (!Objects.equals(oldMetadata, savedProject.getMetadata())) {
            changes.put("metadata", Arrays.asList(oldMetadata, savedProject.getMetadata()));
        }

        if (!changes.isEmpty()) {
            Set<User> users = new LinkedHashSet<>();
            try {
                if (project.getMembers() != null) {
                    users.addAll(project.getMembers().stream()
                            .map(pm -> pm.getUser())
                            .filter(Objects::nonNull)
                            .collect(Collectors.toSet()));
                }
            } catch (Exception ignore) {

            }

            for (User members : users) {
                notificationService.sendSystemNotification(members, Map.of(
                        "event", "PROJECT_UPDATED",
                        "projectId", project.getId(),
                        "projectKey", project.getProjectKey(),
                        "name", project.getName(),
                        "changes", changes
                ));
            }
        }
        return savedProject;
    }

    @Transactional
    public void deleteProject(Long id, User user) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        if (!project.getCreatedBy().getId().equals(user.getId())) {
            throw new SecurityException("You cannot delete this project");
        }

        Set<User> users = new LinkedHashSet<>();
        try {
            if (project.getMembers() != null) {
                users.addAll(project.getMembers().stream()
                        .map(pm -> pm.getUser())
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet()));
            }
        } catch (Exception ignore) {

        }

        for (User members : users) {
            notificationService.sendSystemNotification(members, Map.of(
                    "event", "PROJECT_DELETED",
                    "projectId", project.getId(),
                    "projectKey", project.getProjectKey(),
                    "name", project.getName()
            ));
        }

        project.setDeletedAt(LocalDateTime.now());
        projectRepository.save(project);
    }


}
