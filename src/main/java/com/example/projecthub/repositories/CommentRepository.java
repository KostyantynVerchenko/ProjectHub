package com.example.projecthub.repositories;

import com.example.projecthub.entities.Comment;
import com.example.projecthub.entities.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> getCommentsByTask(Task task);
    Comment getCommentById(Long id);
}
