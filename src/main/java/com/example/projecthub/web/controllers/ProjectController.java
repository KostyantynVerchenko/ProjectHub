package com.example.projecthub.web.controllers;

import com.example.projecthub.entities.Project;
import com.example.projecthub.entities.ProjectMemberId;
import com.example.projecthub.entities.ProjectStatus;
import com.example.projecthub.entities.User;
import com.example.projecthub.services.ProjectMemberService;
import com.example.projecthub.services.ProjectService;
import com.example.projecthub.services.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
public class ProjectController {

    private UserService userService;
    private ProjectService projectService;
    private ProjectMemberService projectMemberService;

    public ProjectController(UserService userService, ProjectService projectService, ProjectMemberService projectMemberService) {
        this.userService = userService;
        this.projectService = projectService;
        this.projectMemberService = projectMemberService;
    }

    @GetMapping("/my-projects")
    public String myProjects(Model model, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        Long userId = user.getId();
        model.addAttribute("projects", projectService.getAllProjectsByUserId(userId));

        return "projects/projects";
    }

    @GetMapping("/projects/{id}")
    public String projectDetails(@PathVariable Long id, Model model) {
        model.addAttribute("project", projectService.getProjectById(id));
        return "projects/project_view";
    }

    @GetMapping("/projects/new")
    public String newProject(Model model) {
        model.addAttribute("project", new Project());
        return "projects/project_form";
    }

    @PostMapping("/projects")
    public String newProject(@RequestParam String projectKey,
                             @RequestParam String name,
                             @RequestParam String description,
                             @RequestParam ProjectStatus status,
                             @RequestParam String visibility,
                             Principal principal) {
        User user = userService.findByEmail(principal.getName());
        projectService.createProject(projectKey, name, description, status, visibility, user);
        return "redirect:/my-projects";
    }

    @PostMapping("/projects/{id}/members")
    public String addMember(@PathVariable Long id,
                            @RequestParam String email,
                            @RequestParam String role) {
        User user = userService.findByEmail(email);
        Project project = projectService.getProjectById(id);

        projectMemberService.addMember(project, user, role);

        return "redirect:/projects/" + id + "/members";
    }

    @GetMapping("/projects/{id}/members")
    public String members(@PathVariable Long id, Model model) {
        Project project = projectService.getProjectById(id);

        model.addAttribute("project", project);
        model.addAttribute("members", project.getMembers());
        return "projects/project_members";
    }

    @GetMapping("/projects/{pid}/members/{uid}/remove")
    public String removeMember(@PathVariable Long pid,
                               @PathVariable Long uid) {
        Project project = projectService.getProjectById(pid);
        User user = userService.findById(uid);

        projectMemberService.removeMember(project, user);

        return "redirect:/projects/" + pid + "/members";
    }

    @GetMapping("/projects/{id}/edit")
    public String editProject(@PathVariable Long id, Model model) {
        Project project = projectService.getProjectById(id);
        model.addAttribute("project", project);
        return "projects/project_form";
    }

    @PostMapping("/projects/{id}")
    public String updateProject(@PathVariable Long id,
                                @ModelAttribute Project projectData,
                                Principal principal) {
        User user = userService.findByEmail(principal.getName());
        projectService.updateProject(id, projectData, user);
        return "redirect:/projects/" + id;
    }

    @GetMapping("/projects/{id}/delete")
    public String deleteProject(@PathVariable Long id, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        projectService.deleteProject(id, user);
        return "redirect:/my-projects";
    }


}
