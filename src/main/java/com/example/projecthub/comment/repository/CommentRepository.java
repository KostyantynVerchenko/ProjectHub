package com.example.projecthub.comment.repository;

import com.example.projecthub.comment.domain.Comment;
import com.example.projecthub.task.domain.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> getCommentsByTask(Task task);
    Comment getCommentById(Long id);
}
