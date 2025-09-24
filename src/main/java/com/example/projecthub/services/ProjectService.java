package com.example.projecthub.services;

import com.example.projecthub.entities.Project;
import com.example.projecthub.entities.ProjectStatus;
import com.example.projecthub.entities.User;
import com.example.projecthub.repositories.ProjectRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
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

        return this.projectRepository.save(project);
    }

    @Transactional
    public Project updateProject(Long id, Project projectData, User user) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        project.setName(projectData.getName());
        project.setDescription(projectData.getDescription());
        project.setStatus(projectData.getStatus());
        project.setVisibility(projectData.getVisibility());
        project.setStartDate(projectData.getStartDate());
        project.setEndDate(projectData.getEndDate());

        return projectRepository.save(project);
    }

    @Transactional
    public void deleteProject(Long id, User user) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        if (!project.getCreatedBy().getId().equals(user.getId())) {
            throw new SecurityException("You cannot delete this project");
        }

        projectRepository.delete(project);
    }


}
