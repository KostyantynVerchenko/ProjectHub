package com.example.projecthub.services;

import com.example.projecthub.entities.Project;
import com.example.projecthub.entities.ProjectStatus;
import com.example.projecthub.entities.User;
import com.example.projecthub.repositories.ProjectRepository;
import com.example.projecthub.web.dto.UpdateProjectRequest;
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

    public Project createProject(String projectKey, String name, String description, ProjectStatus status, String visibility, User user) {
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

        return project;
    }

    @Transactional
    public Project updateProject(Long id, UpdateProjectRequest updateProjectRequest, User user) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        String oldName = project.getName();
        String oldDescription = project.getDescription();
        ProjectStatus oldStatus = project.getStatus();
        String oldVisibility = project.getVisibility();
        LocalDate oldStartDate = project.getStartDate();
        LocalDate oldEndDate = project.getEndDate();

        project.setName(updateProjectRequest.getName());
        project.setDescription(updateProjectRequest.getDescription());
        project.setStatus(updateProjectRequest.getStatus());
        project.setVisibility(updateProjectRequest.getVisibility());
        project.setStartDate(updateProjectRequest.getStartDate());
        project.setEndDate(updateProjectRequest.getEndDate());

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

        projectRepository.delete(project);
    }


}
