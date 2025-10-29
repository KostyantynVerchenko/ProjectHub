package com.example.projecthub.task.repository;

import com.example.projecthub.project.domain.Project;
import com.example.projecthub.task.domain.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByProjectId(Long projectId);
    Optional<Task> findById(Long id);
    int countByProject(Project project);

    @Modifying(clearAutomatically = true)
    @Query("delete from Task t where t.deletedAt is not null and t.deletedAt <: threshold")
    int deleteAllByDeletedAtBefore(@Param("threshold") LocalDateTime threshold);

    @Query(value = "SELECT t.* FROM tasks t " +
            "WHERE t.deleted_at IS NULL " +
            "AND t.search_text @@ plainto_tsquery('english', :q) " +
            "ORDER BY ts_rank_cd(t.search_text, plainto_tsquery('english', :q)) DESC",
            nativeQuery = true)
    List<Task> searchByPlainQuery(@Param("q") String q);
}
