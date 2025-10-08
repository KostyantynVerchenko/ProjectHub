package com.example.projecthub.web.controllers;

import com.example.projecthub.entities.Project;
import com.example.projecthub.entities.User;
import com.example.projecthub.services.ProjectMemberService;
import com.example.projecthub.services.ProjectService;
import com.example.projecthub.services.UserService;
import com.example.projecthub.web.dto.AddMemberRequest;
import com.example.projecthub.web.dto.ProjectMemberDto;
import com.example.projecthub.web.dto.UserDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api")
public class ProjectMemberController {

    UserService userService;
    ProjectService projectService;
    ProjectMemberService projectMemberService;

    public ProjectMemberController(UserService userService, ProjectService projectService, ProjectMemberService projectMemberService) {
        this.userService = userService;
        this.projectService = projectService;
        this.projectMemberService = projectMemberService;
    }

    @PostMapping("/projects/{id}/members")
    public ResponseEntity<Object> addMember(@PathVariable Long id, @Valid @RequestBody AddMemberRequest addMemberRequest) {
        User user = userService.findByEmail(addMemberRequest.getEmail());
        Project project = projectService.getProjectById(id);

        projectMemberService.addMember(project, user, addMemberRequest.getRole());

        URI location = URI.create("/api/projects/" + id + "/members/" + user.getId());

        return ResponseEntity.created(location).body("Created");
    }

    @GetMapping("/projects/{id}/members")
    public ResponseEntity<Object> members(@PathVariable Long id) {
        Project project = projectService.getProjectById(id);

        var members = project.getMembers().stream()
                .map(pm -> new ProjectMemberDto(
                        new UserDto(pm.getUser()), pm.getRole() != null ? pm.getRole() : null, pm.getJoinedAt()
                )).toList();


        return ResponseEntity.ok(members);
    }

    @DeleteMapping("/projects/{pid}/members/{uid}/remove")
    public ResponseEntity<Object> removeMember(@PathVariable Long pid,
                                               @PathVariable Long uid) {
        Project project = projectService.getProjectById(pid);
        User user = userService.findById(uid);

        projectMemberService.removeMember(project, user);

        return ResponseEntity.noContent().build();
    }
}
