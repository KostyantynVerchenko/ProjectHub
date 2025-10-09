package com.example.projecthub.task.repository;

import com.example.projecthub.project.domain.Project;
import com.example.projecthub.task.domain.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByProjectId(Long projectId);
    Optional<Task> findById(Long id);
    int countByProject(Project project);
}
