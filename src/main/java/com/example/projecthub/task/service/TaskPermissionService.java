package com.example.projecthub.task.service;

import com.example.projecthub.attachment.domain.Attachment;
import com.example.projecthub.comment.domain.Comment;
import com.example.projecthub.project.domain.Project;
import com.example.projecthub.projectmember.service.ProjectMemberService;
import com.example.projecthub.task.domain.Task;
import com.example.projecthub.user.domain.User;
import org.springframework.stereotype.Service;

@Service
public class TaskPermissionService {
    private final ProjectMemberService projectMemberService;

    public TaskPermissionService(ProjectMemberService projectMemberService) {
        this.projectMemberService = projectMemberService;
    }

    private boolean isSameUser(User firstUser, User secondUser) {
        if (firstUser == null || secondUser == null) {
            return false;
        }
        return firstUser.getId().equals(secondUser.getId());
    }

    public void assertCanCreateTask(Project project, User user) {
        if (!projectMemberService.hasManagerPrivileges(project, user)) {
            throw new SecurityException("You do not have permission to create a task in this project");
        }
    }

    public boolean canView(Task task, User user) {
        if (task == null || user == null) {
            return false;
        }
        if (projectMemberService.isProjectMember(task.getProject(), user)) {
            return true;
        }

        return isSameUser(task.getReporter(), user) || isSameUser(task.getAssignee(), user) || isSameUser(task.getCreatedBy(), user);
    }

    public void assertCanViewTask(Task task, User user) {
        if (!canView(task, user)) {
            throw new SecurityException("You do not have permission to view this task");
        }
    }

    public boolean canParticipate(Task task, User user) {
        if (task == null || user == null) {
            return false;
        }

        return projectMemberService.isProjectMember(task.getProject(), user) || isSameUser(task.getReporter(), user) || isSameUser(task.getAssignee(), user);
    }

    public void assertCanParticipate(Task task, User user) {
        if (!canParticipate(task, user)) {
            throw new SecurityException("You do not have permission to interact with this task");
        }
    }

    public void assertCanEditTaskAsUser(Task task, User user) {
        if (!isSameUser(task.getAssignee(), user) && !isSameUser(task.getReporter(), user) && !projectMemberService.hasManagerPrivileges(task.getProject(), user)) {
            throw new SecurityException("You do not have permission to edit this task");
        }
    }

    public void assertManager(Task task, User user) {
        if (!projectMemberService.hasManagerPrivileges(task.getProject(), user)) {
            throw new SecurityException("You do not have permission to manage this task");
        }
    }

    public void assertCanDeleteTask(Task task, User user) {
        if (!isSameUser(task.getCreatedBy(), user) && !projectMemberService.hasManagerPrivileges(task.getProject(), user)) {
            throw new SecurityException("You do not have permission to delete this task");
        }
    }

    public void assertCanEditComment(Task task, Comment comment, User user) {
        if (!isSameUser(comment.getAuthor(), user)) {
            throw new SecurityException("You do not have permission to edit this comment");
        }
    }

    public void assertCanUploadAttachment(Task task, User user) {
        if (!canParticipate(task, user)) {
            throw new SecurityException("You do not have permission to upload attachments to this task");
        }
    }

    public void assertCanDeleteAttachment(Task task, Attachment attachment, User user) {
        if (!isSameUser(attachment.getUploadedBy(), user) && !projectMemberService.hasManagerPrivileges(task.getProject(), user)) {
            throw new SecurityException("You do not have permission to delete this attachment");
        }
    }
}
