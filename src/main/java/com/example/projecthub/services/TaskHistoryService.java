package com.example.projecthub.services;

import com.example.projecthub.entities.Task;
import com.example.projecthub.entities.TaskHistory;
import com.example.projecthub.entities.User;
import com.example.projecthub.repositories.TaskHistoryRepository;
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
