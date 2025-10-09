package com.example.projecthub.projectmember.service;

import com.example.projecthub.project.domain.Project;
import com.example.projecthub.projectmember.domain.ProjectMember;
import com.example.projecthub.projectmember.domain.id.ProjectMemberId;
import com.example.projecthub.notification.service.NotificationService;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.projectmember.repository.ProjectMemberRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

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
