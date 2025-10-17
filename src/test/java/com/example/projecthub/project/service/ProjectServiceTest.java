package com.example.projecthub.project.service;

import com.example.projecthub.notification.service.NotificationService;
import com.example.projecthub.project.domain.Project;
import com.example.projecthub.project.domain.ProjectStatus;
import com.example.projecthub.project.repository.ProjectRepository;
import com.example.projecthub.projectmember.domain.ProjectMember;
import com.example.projecthub.projectmember.service.ProjectMemberService;
import com.example.projecthub.user.domain.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {
    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private ProjectMemberService projectMemberService;

    @InjectMocks
    private ProjectService projectService;

    @Test
    void getProjectForUser_throwAccessDeniedException_whenUserIsNotMember() {
        Long projectId = 1L;

        User owner = new User("owner@example.com", "123456789", "OwnerFirstName", "OwnerLastName", "OwnerDisplayName");
        User member = new User("member@example.com", "123456789", "MemberFirstName", "MemberLastName", "MemberDisplayName");

        Project project = new Project("11PK", "ProjectName", "ProjectDesc", ProjectStatus.ON_HOLD, "PRIVATE");
        project.setId(projectId);
        project.setLead(owner);
        project.setCreatedBy(owner);
        project.setMembers(Set.of());

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        doThrow(new AccessDeniedException("Access denied"))
                .when(projectMemberService).assertProjectMembership(project, member);

        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () -> projectService.getProjectForUser(projectId, member));

        assertEquals("Access denied", exception.getMessage());

        verify(projectRepository, times(1)).findById(projectId);
        verify(projectMemberService, times(1)).assertProjectMembership(project, member);
        verifyNoMoreInteractions(projectRepository, projectMemberService, notificationService);
    }

    @Test
    void getProjectForUser_throwAccessDeniedException_whenUserIsMember() {
        Long projectId = 2L;

        User owner = new User("owner@example.com", "123456789", "OwnerFirstName", "OwnerLastName", "OwnerDisplayName");
        User member = new User("member@example.com", "123456789", "MemberFirstName", "MemberLastName", "MemberDisplayName");

        Project project = new Project("22PK", "ProjectName", "ProjectDesc", ProjectStatus.ON_HOLD, "PRIVATE");
        project.setId(projectId);
        project.setLead(owner);
        project.setCreatedBy(owner);

        ProjectMember projectMember = new ProjectMember();
        projectMember.setProject(project);
        projectMember.setUser(member);

        project.setMembers(Set.of(projectMember));

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        Project projectResult = projectService.getProjectForUser(projectId, member);

        assertNotNull(projectResult);
        assertEquals(project, projectResult);

        verify(projectRepository, times(1)).findById(projectId);
        verify(projectMemberService, times(1)).assertProjectMembership(project, member);
        verifyNoMoreInteractions(projectRepository, projectMemberService, notificationService);
    }
}