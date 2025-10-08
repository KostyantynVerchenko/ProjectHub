package com.example.projecthub.web.controllers;

import com.example.projecthub.entities.Project;
import com.example.projecthub.entities.User;
import com.example.projecthub.services.ProjectService;
import com.example.projecthub.services.UserService;
import com.example.projecthub.web.dto.NewProjectRequest;
import com.example.projecthub.web.dto.ProjectResponse;
import com.example.projecthub.web.dto.UpdateProjectRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.security.Principal;

import static org.springframework.http.ResponseEntity.ok;

@RestController
@RequestMapping("/api")
public class ProjectController {

    private UserService userService;
    private ProjectService projectService;

    public ProjectController(UserService userService, ProjectService projectService) {
        this.userService = userService;
        this.projectService = projectService;
    }

    @GetMapping("/projects")
    public ResponseEntity<Object> myProjects(Principal principal) {
        User user = userService.findByEmail(principal.getName());
        Long userId = user.getId();
        var projects = projectService.getAllProjectsByUserId(userId);

        return ok(projects.stream().map(ProjectResponse::new).toList());
    }

    @PostMapping("/projects")
    public ResponseEntity<Object> newProject(@RequestBody NewProjectRequest newProjectRequest,
                                             Principal principal) {
        User user = userService.findByEmail(principal.getName());
        Project newProject = projectService.createProject(newProjectRequest.getProjectKey(), newProjectRequest.getName(), newProjectRequest.getDescription(), newProjectRequest.getStatus(), newProjectRequest.getVisibility(), user);
        URI newProjectUri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(newProject.getId()).toUri();

        return ResponseEntity.created(newProjectUri).body(newProjectUri.toString());
    }

    @GetMapping("/projects/{id}")
    public ResponseEntity<Object> projectDetails(@PathVariable Long id) {
        Project project = projectService.getProjectById(id);
        ProjectResponse projectResponse = new ProjectResponse(project);
        return ok(projectResponse);
    }

    @PutMapping("/projects/{id}")
    public ResponseEntity<Object> updateProject(@PathVariable Long id,
                                @RequestBody UpdateProjectRequest updateProjectRequest,
                                Principal principal) {
        User user = userService.findByEmail(principal.getName());

        Project project = new Project();

        project.setName(updateProjectRequest.getName());
        project.setDescription(updateProjectRequest.getDescription());
        project.setStatus(updateProjectRequest.getStatus());
        project.setVisibility(updateProjectRequest.getVisibility());
        project.setStartDate(updateProjectRequest.getStartDate());
        project.setEndDate(updateProjectRequest.getEndDate());

        Project updatedProject = projectService.updateProject(id, project, user);

        return ok(new ProjectResponse(updatedProject));
    }

    @DeleteMapping("/projects/{id}/delete")
    public ResponseEntity<Object> deleteProject(@PathVariable Long id, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        projectService.deleteProject(id, user);

        return ResponseEntity.noContent().build();
    }
}
