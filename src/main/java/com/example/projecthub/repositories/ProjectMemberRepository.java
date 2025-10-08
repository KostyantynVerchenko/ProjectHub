package com.example.projecthub.repositories;

import com.example.projecthub.entities.Project;
import com.example.projecthub.entities.ProjectMember;
import com.example.projecthub.entities.ProjectMemberId;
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
