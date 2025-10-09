package com.example.projecthub.attachment.repository;

import com.example.projecthub.attachment.domain.Attachment;
import com.example.projecthub.task.domain.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    List<Attachment> findAllByTask(Task task);
    List<Attachment> findAllByTask_Id(Long id);
}
