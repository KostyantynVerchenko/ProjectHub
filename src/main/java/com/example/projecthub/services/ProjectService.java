package com.example.projecthub.services;

import com.example.projecthub.entities.Project;
import com.example.projecthub.entities.ProjectStatus;
import com.example.projecthub.entities.User;
import com.example.projecthub.repositories.ProjectRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final NotificationService notificationService;

    public ProjectService(ProjectRepository projectRepository, NotificationService notificationService) {
        this.projectRepository = projectRepository;
        this.notificationService = notificationService;
    }

    public List<Project> getAllProjectsByUserId(Long id) {
        return this.projectRepository.findByCreatedById(id);
    }

    public Project getProjectById(Long id) {
        return this.projectRepository.findById(id).get();
    }

    public void createProject(String projectKey, String name, String description, ProjectStatus status, String visibility, User user) {
        if (this.projectRepository.existsProjectByProjectKey(projectKey)) {
            throw new IllegalArgumentException("Project already exists");
        }

        Project project = new Project();
        project.setProjectKey(projectKey);
        project.setName(name);
        project.setDescription(description);
        project.setStatus(status);
        project.setVisibility(visibility);
        project.setCreatedBy(user);
        project.setLead(user);

        this.projectRepository.save(project);

        notificationService.sendSystemNotification(user, Map.of(
                "event", "PROJECT_CREATED",
                "projectId", project.getId(),
                "projectKey", project.getProjectKey(),
                "name", project.getName()
        ));
    }

    @Transactional
    public void updateProject(Long id, Project projectData, User user) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        String oldName = project.getName();
        String oldDescription = project.getDescription();
        ProjectStatus oldStatus = project.getStatus();
        String oldVisibility = project.getVisibility();
        LocalDate oldStartDate = project.getStartDate();
        LocalDate oldEndDate = project.getEndDate();

        project.setName(projectData.getName());
        project.setDescription(projectData.getDescription());
        project.setStatus(projectData.getStatus());
        project.setVisibility(projectData.getVisibility());
        project.setStartDate(projectData.getStartDate());
        project.setEndDate(projectData.getEndDate());

        projectRepository.save(project);

        Map<String, Object> changes = new LinkedHashMap<>();
        if (!Objects.equals(oldName, project.getName())) {
            changes.put("name", List.of(oldName, project.getName()));
        }
        if (!Objects.equals(oldDescription, project.getDescription())) {
            changes.put("description", List.of(oldDescription, project.getDescription()));
        }
        if (!Objects.equals(oldStatus, project.getStatus())) {
            changes.put("status", List.of(oldStatus, project.getStatus()));
        }
        if (!Objects.equals(oldVisibility, project.getVisibility())) {
            changes.put("visibility", List.of(oldVisibility, project.getVisibility()));
        }
        if (!Objects.equals(oldStartDate, project.getStartDate())) {
            changes.put("startDate", List.of(oldStartDate, project.getStartDate()));
        }
        if (!Objects.equals(oldEndDate, project.getEndDate())) {
            changes.put("endDate", List.of(oldEndDate, project.getEndDate()));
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

        projectRepository.delete(project);
    }


}
