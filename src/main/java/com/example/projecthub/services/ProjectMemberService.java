package com.example.projecthub.services;

import com.example.projecthub.entities.Project;
import com.example.projecthub.entities.ProjectMember;
import com.example.projecthub.entities.ProjectMemberId;
import com.example.projecthub.entities.User;
import com.example.projecthub.repositories.ProjectMemberRepository;
import org.springframework.stereotype.Service;

@Service
public class ProjectMemberService {
    private ProjectMemberRepository projectMemberRepository;

    public ProjectMemberService(ProjectMemberRepository projectMemberRepository) {
        this.projectMemberRepository = projectMemberRepository;
    }

    public void addMember(Project project, User user, String role) {

        ProjectMemberId projectMemberId = new ProjectMemberId(project.getId(), user.getId());

        ProjectMember member = new ProjectMember();
        member.setProjectMemberId(projectMemberId);
        member.setProject(project);
        member.setUser(user);
        member.setRole(role);

        projectMemberRepository.save(member);
    }

    public void removeMember(Project project, User user) {
        ProjectMemberId projectMemberId = new ProjectMemberId(project.getId(), user.getId());

        projectMemberRepository.deleteProjectMemberByProjectMemberId(projectMemberId);
    }
}
