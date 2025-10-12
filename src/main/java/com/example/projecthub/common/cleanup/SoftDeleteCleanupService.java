package com.example.projecthub.common.cleanup;

import com.example.projecthub.comment.repository.CommentRepository;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SoftDeleteCleanupService {
    private final CommentRepository commentRepository;

    public SoftDeleteCleanupService(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    @Scheduled(fixedDelayString = "${app.soft-delete.interval}")
    @Transactional
    public void cleanAllSoftDeletedRecord() {
        LocalDateTime threshold = LocalDateTime.now().minusHours(1);

        commentRepository.deleteAllByDeletedAtBefore(threshold);
    }
}
