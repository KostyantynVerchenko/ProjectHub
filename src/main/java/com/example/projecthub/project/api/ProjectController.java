package com.example.projecthub.project.api;

import com.example.projecthub.project.api.request.ProjectCreateRequest;
import com.example.projecthub.project.api.request.ProjectUpdateRequest;
import com.example.projecthub.project.api.response.ProjectResponse;
import com.example.projecthub.project.domain.Project;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.project.service.ProjectService;
import com.example.projecthub.user.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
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
    public ResponseEntity<Object> newProject(@Valid @RequestBody ProjectCreateRequest newProjectRequest,
                                             Principal principal) {
        User user = userService.findByEmail(principal.getName());
        Project newProject = projectService.createProject(
                newProjectRequest.getProjectKey(),
                newProjectRequest.getName(),
                newProjectRequest.getDescription(),
                newProjectRequest.getStatus(),
                newProjectRequest.getVisibility(),
                newProjectRequest.getStartDate(),
                newProjectRequest.getEndDate(),
                newProjectRequest.getMetadata(),
                user);
        URI newProjectUri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(newProject.getId()).toUri();

        return ResponseEntity.created(newProjectUri).body(newProjectUri.toString());
    }

    @GetMapping("/projects/{id}")
    public ResponseEntity<Object> projectDetails(@PathVariable @Positive Long id, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        Project project = projectService.getProjectForUser(id, user);
        ProjectResponse projectResponse = new ProjectResponse(project);
        return ok(projectResponse);
    }

    @PutMapping("/projects/{id}")
    public ResponseEntity<Object> updateProject(@PathVariable @Positive Long id,
                                @Valid @RequestBody ProjectUpdateRequest updateProjectRequest,
                                Principal principal) {
        User user = userService.findByEmail(principal.getName());
        Project updatedProject = projectService.updateProject(id, updateProjectRequest, user);

        return ok(new ProjectResponse(updatedProject));
    }

    @DeleteMapping("/projects/{id}/delete")
    public ResponseEntity<Object> deleteProject(@PathVariable @Positive Long id, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        projectService.deleteProject(id, user);

        return ResponseEntity.noContent().build();
    }
}
