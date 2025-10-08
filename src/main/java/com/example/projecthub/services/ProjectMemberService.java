package com.example.projecthub.services;

import com.example.projecthub.entities.Project;
import com.example.projecthub.entities.ProjectMember;
import com.example.projecthub.entities.ProjectMemberId;
import com.example.projecthub.entities.User;
import com.example.projecthub.repositories.ProjectMemberRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
public class ProjectMemberService {
    private final NotificationService notificationService;
    private ProjectMemberRepository projectMemberRepository;

    public ProjectMemberService(ProjectMemberRepository projectMemberRepository, NotificationService notificationService) {
        this.projectMemberRepository = projectMemberRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public void addMember(Project project, User user, String role) {

        if (projectMemberRepository.existsByProject_IdAndUser_Id(project.getId(), user.getId())) {
            throw new IllegalArgumentException("Already exists");
        }

        ProjectMemberId projectMemberId = new ProjectMemberId(project.getId(), user.getId());

        ProjectMember member = new ProjectMember();
        member.setProjectMemberId(projectMemberId);
        member.setProject(project);
        member.setUser(user);
        member.setRole(role);

        projectMemberRepository.save(member);
        notificationService.sendProjectInviteNotification(
                user,
                Map.of(
                        "event", "PROJECT_INVITE",
                        "projectId", project.getId(),
                        "projectKey", project.getProjectKey(),
                        "projectName", project.getName(),
                        "role", role
                )
        );

    }

    @Transactional
    public void removeMember(Project project, User user) {
        int deleted = projectMemberRepository.deleteByProjectIdAndUserId(project.getId(), user.getId());
        if (deleted == 0) {
            throw new IllegalArgumentException("Member not found");
        }
    }
}
