package com.example.projecthub.projectmember.api;

import com.example.projecthub.common.response.UserSummaryResponse;
import com.example.projecthub.project.domain.Project;
import com.example.projecthub.projectmember.api.request.ProjectMemberAddRequest;
import com.example.projecthub.projectmember.api.request.ProjectMemberRoleUpdateRequest;
import com.example.projecthub.projectmember.api.response.ProjectMemberResponse;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.projectmember.service.ProjectMemberService;
import com.example.projecthub.project.service.ProjectService;
import com.example.projecthub.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.security.Principal;

import static org.springframework.http.ResponseEntity.ok;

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
    public ResponseEntity<Object> addMember(@PathVariable Long id, @Valid @RequestBody ProjectMemberAddRequest addMemberRequest, Principal principal) {
        User actor = userService.findByEmail(principal.getName());
        User user = userService.findByEmail(addMemberRequest.getEmail());
        Project project = projectService.getProjectById(id);

        projectMemberService.addMember(project, user, addMemberRequest.getRole(), actor);

        URI location = URI.create("/api/projects/" + id + "/members/" + user.getId());

        return ResponseEntity.created(location).body("Created");
    }

    @GetMapping("/projects/{id}/members")
    public ResponseEntity<Object> members(@PathVariable Long id) {
        Project project = projectService.getProjectById(id);

        var members = project.getMembers().stream()
                .map(pm -> new ProjectMemberResponse(
                        new UserSummaryResponse(pm.getUser()), pm.getRole(), pm.getJoinedAt()
                )).toList();


        return ok(members);
    }

    @DeleteMapping("/projects/{pid}/members/{uid}/remove")
    public ResponseEntity<Object> removeMember(@PathVariable Long pid,
                                               @PathVariable Long uid,
                                               Principal principal) {
        Project project = projectService.getProjectById(pid);
        User user = userService.findById(uid);
        User actor = userService.findByEmail(principal.getName());

        projectMemberService.removeMember(project, user, actor);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/projects/{pid}/members/{uid}/role")
    public ResponseEntity<Object> changeRole(@PathVariable Long pid,
                                             @PathVariable Long uid,
                                             @Valid @RequestBody ProjectMemberRoleUpdateRequest projectMemberRoleUpdateRequest,
                                             Principal principal) {
        Project project = projectService.getProjectById(pid);
        User member = userService.findById(uid);
        User actor = userService.findByEmail(principal.getName());

        projectMemberService.updateMemberRole(project, member, projectMemberRoleUpdateRequest.getRole(), actor);

        return ok().build();
    }
}
