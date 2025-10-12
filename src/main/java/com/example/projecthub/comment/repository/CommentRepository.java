package com.example.projecthub.comment.repository;

import com.example.projecthub.comment.domain.Comment;
import com.example.projecthub.task.domain.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    @Query("select c from Comment c where c.task = :task and c.deletedAt is null order by c.createdAt")
    List<Comment> getCommentsByTask(@Param("task") Task task);

    @Query("select c from Comment c where c.id = :id and c.deletedAt is null ")
    Comment getCommentById(@Param("id") Long id);

    @Modifying
    @Query("delete from Comment c where c.deletedAt is not null and c.deletedAt < :threshold")
    int deleteAllByDeletedAtBefore(@Param("threshold") LocalDateTime threshold);
}
