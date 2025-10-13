package com.example.projecthub.projectmember.service;

import com.example.projecthub.project.domain.Project;
import com.example.projecthub.projectmember.domain.ProjectMember;
import com.example.projecthub.projectmember.domain.ProjectRole;
import com.example.projecthub.projectmember.domain.id.ProjectMemberId;
import com.example.projecthub.notification.service.NotificationService;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.projectmember.repository.ProjectMemberRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class ProjectMemberService {
    private final NotificationService notificationService;
    private final ProjectMemberRepository projectMemberRepository;

    public ProjectMemberService(ProjectMemberRepository projectMemberRepository, NotificationService notificationService) {
        this.projectMemberRepository = projectMemberRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public void addMember(Project project, User user, ProjectRole role, User actor) {

        assertOwnerRequest(project, actor);
        validateAssignableRole(role);

        if (projectMemberRepository.existsByProject_IdAndUser_Id(project.getId(), user.getId())) {
            throw new IllegalArgumentException("Already exists");
        }

        notificationService.sendProjectInviteNotification(
                user,
                Map.of(
                        "event", "PROJECT_INVITE",
                        "projectId", project.getId(),
                        "projectKey", project.getProjectKey(),
                        "projectName", project.getName(),
                        "role", role.name()
                )
        );
        createMembership(project, user, role);
    }

    @Transactional
    public void removeMember(Project project, User user, User actor) {
        assertOwnerRequest(project, actor);

        ProjectMember member = projectMemberRepository.findByProject_IdAndUser_Id(project.getId(), user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Not found"));

        if (member.getRole() != null && member.getRole().isOwner()) {
            throw new IllegalArgumentException("Cannot remove owner");
        }

        projectMemberRepository.delete(member);
        project.getMembers().remove(member);
    }

    @Transactional
    public void updateMemberRole(Project project, User user, ProjectRole role, User actor) {
        assertOwnerRequest(project, actor);
        validateAssignableRole(role);

        ProjectMember member = projectMemberRepository.findByProject_IdAndUser_Id(project.getId(), user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Not found"));

        if (member.getRole() != null && member.getRole().isOwner()) {
            throw new IllegalArgumentException("Cannot change owner role");
        }

        member.setRole(role);
        projectMemberRepository.save(member);
    }

    @Transactional
    public void registerOwner(Project project, User owner) {
        if (project == null || owner == null) {
            return;
        }

        Optional<ProjectMember> existingMember = projectMemberRepository.findByProject_IdAndUser_Id(project.getId(), owner.getId());
        if (existingMember.isPresent()) {
            ProjectMember member = existingMember.get();
            if (member.getRole() == null || !member.getRole().isOwner()) {
                member.setRole(ProjectRole.OWNER);
                projectMemberRepository.save(member);
            }
            return;
        }
        createMembership(project, owner, ProjectRole.OWNER);
    }

    private ProjectMember createMembership(Project project, User user, ProjectRole role) {
        ProjectMemberId memberId = new ProjectMemberId(project.getId(), user.getId());
        ProjectMember member = new ProjectMember();
        member.setProjectMemberId(memberId);
        member.setProject(project);
        member.setUser(user);
        member.setRole(role);

        ProjectMember savedMember = projectMemberRepository.save(member);
        project.getMembers().add(savedMember);

        return savedMember;
    }

    private void validateAssignableRole(ProjectRole role) {
        if (role == null || role.isOwner()) {
            throw new IllegalArgumentException("Invalid role");
        }
    }

    private void assertOwnerRequest(Project project, User actor) {
        if (project.getCreatedBy() == null || actor == null || !project.getCreatedBy().getId().equals(actor.getId())) {
            throw new IllegalArgumentException("Not owner request");
        }
    }

    private boolean isSameUser(User user1, User user2) {
        if (user1 == null || user2 == null) {
            return false;
        }

        return user1.getId().equals(user2.getId());
    }

    public boolean isProjectMember(Project project, User user) {
        if (project == null || user == null || user.getId() == null) {
            return false;
        }
        if (isSameUser(project.getCreatedBy(), user) || isSameUser(project.getLead(), user)) {
            return true;
        }

        return projectMemberRepository.existsByProject_IdAndUser_Id(project.getId(), user.getId());
    }

    public boolean hasManagerPrivileges(Project project, User user) {
        if (project == null || user == null || user.getId() == null) {
            return false;
        }
        if (isSameUser(project.getCreatedBy(), user) || isSameUser(project.getLead(), user)) {
            return true;
        }

        return projectMemberRepository.findByProject_IdAndUser_Id(project.getId(), user.getId())
                .map(ProjectMember::getRole)
                .filter(role -> role != null && role.isManagerOrOwner())
                .isPresent();
    }

    public void assertProjectMembership(Project project, User user) {
        if (!isProjectMember(project, user)) {
            throw new IllegalArgumentException("You are not a project member");
        }
    }

    public void assertManagerPrivileges(Project project, User user) {
        if (!hasManagerPrivileges(project, user)) {
            throw new IllegalArgumentException("You are not allowed to manage this project");
        }
    }
}
