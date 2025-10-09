package com.example.projecthub.project.repository;

import com.example.projecthub.project.domain.Project;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByCreatedById(Long userId);
    boolean existsProjectByProjectKey(String projectKey);

    @EntityGraph(attributePaths = {"members", "members.user"})
    Optional<Project> findById(Long id);
}
