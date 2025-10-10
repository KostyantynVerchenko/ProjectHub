package com.example.projecthub.task.api.request;

import com.example.projecthub.task.domain.TaskStatus;

public class UserTaskUpdateRequest {

    private TaskStatus status;
    private Integer timeSpentMinutes;
    private Integer progressPercent;

    public UserTaskUpdateRequest() {

    }

    public UserTaskUpdateRequest(TaskStatus status, Integer timeSpentMinutes, Integer progressPercent) {
        this.status = status;
        this.timeSpentMinutes = timeSpentMinutes;
        this.progressPercent = progressPercent;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public Integer getTimeSpentMinutes() {
        return timeSpentMinutes;
    }

    public void setTimeSpentMinutes(Integer timeSpentMinutes) {
        this.timeSpentMinutes = timeSpentMinutes;
    }

    public Integer getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(Integer progressPercent) {
        this.progressPercent = progressPercent;
    }
}
