package com.example.projecthub.repositories;

import com.example.projecthub.entities.Project;
import com.example.projecthub.entities.ProjectMember;
import com.example.projecthub.entities.ProjectMemberId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, ProjectMemberId> {
    List<ProjectMember> findByProject(Project project);
    boolean existsByProjectIdAndUserId(Long projectId, Long userId);
    void deleteProjectMemberByProjectMemberId(ProjectMemberId projectMemberId);
}
