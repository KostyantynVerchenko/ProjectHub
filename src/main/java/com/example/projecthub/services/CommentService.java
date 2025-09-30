package com.example.projecthub.services;

import com.example.projecthub.entities.Comment;
import com.example.projecthub.entities.Task;
import com.example.projecthub.entities.User;
import com.example.projecthub.repositories.CommentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService {
    private CommentRepository commentRepository;

    public CommentService(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    public Comment addComment(Task task, User author, String body) {
        Comment comment = new Comment();

        comment.setAuthor(author);
        comment.setBody(body);
        comment.setTask(task);

        return commentRepository.save(comment);
    }

    public List<Comment> getComments(Task task) {
        return commentRepository.getCommentsByTask(task);
    }

    @Transactional
    public Comment updateComment(Comment comment, String body) {
        comment.setBody(body);
        comment.setEditedAt(LocalDateTime.now());
        return commentRepository.save(comment);
    }

    @Transactional
    public void deleteComment(Comment comment) {
        comment.setDeletedAt(LocalDateTime.now());
        commentRepository.save(comment);
    }

    public Comment getCommentById(Long id) {
        return commentRepository.getCommentById(id);
    }
}
