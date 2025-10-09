package com.example.projecthub.task.service;

import com.example.projecthub.task.domain.Task;
import com.example.projecthub.task.domain.TaskHistory;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.task.repository.TaskHistoryRepository;
import org.springframework.stereotype.Service;

@Service
public class TaskHistoryService {

    private TaskHistoryRepository taskHistoryRepository;

    public TaskHistoryService(TaskHistoryRepository taskHistoryRepository) {
        this.taskHistoryRepository = taskHistoryRepository;
    }

    public void saveTask(Task task, User user, String changeType, String oldValue, String newValue, String comment) {
        TaskHistory taskHistory = new TaskHistory();
        taskHistory.setTask(task);
        taskHistory.setChangedBy(user);
        taskHistory.setChangeType(changeType);
        taskHistory.setOldValue(oldValue);
        taskHistory.setNewValue(newValue);
        taskHistory.setComment(comment);

        taskHistoryRepository.save(taskHistory);
    }
}
