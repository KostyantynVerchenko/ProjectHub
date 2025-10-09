package com.example.projecthub.projectmember.repository;

import com.example.projecthub.project.domain.Project;
import com.example.projecthub.projectmember.domain.ProjectMember;
import com.example.projecthub.projectmember.domain.id.ProjectMemberId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, ProjectMemberId> {
    List<ProjectMember> findByProject(Project project);
    boolean existsByProject_IdAndUser_Id(Long projectId, Long userId);

    @Modifying
    @Query(value = "DELETE FROM project_members WHERE project_id = :pid AND user_id = :uid", nativeQuery = true)
    int deleteByProjectIdAndUserId(@Param("pid") Long pid, @Param("uid") Long uid);
}
