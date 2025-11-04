package com.example.projecthub.user.service;

import com.example.projecthub.notification.service.NotificationService;
import com.example.projecthub.role.domain.Role;
import com.example.projecthub.role.domain.RoleName;
import com.example.projecthub.role.service.RoleService;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleService roleService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUser() {
        String email = "example@email.com";
        String rawPassword = "123456789";
        String encodedPassword = "encoded123456789";

        Role role = new Role();
        role.setName(RoleName.ROLE_USER);

        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(roleService.findByName(RoleName.ROLE_USER)).thenReturn(role);

        when(userRepository.existsByEmail(email)).thenReturn(false);

        userService.registerUser(email, rawPassword, "FirstName", "LastName", "DisplayName");

        verify(passwordEncoder).encode(rawPassword);
        verify(roleService).findByName(RoleName.ROLE_USER);
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();

        verify(notificationService).sendSystemNotification(eq(savedUser), anyMap());

        assertEquals(email, savedUser.getEmail());
        assertEquals(encodedPassword, savedUser.getPasswordHash());
        assertTrue(savedUser.getRoles().contains(role));
        assertEquals(1, savedUser.getRoles().size());
    }

    @Test
    void registerUserWithExistingEmail() {
        String email = "example@email.com";
        String password = "987654321";

        when(userRepository.existsByEmail(email)).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.registerUser(email, password, "FirstName", "LastName", "DisplayName");
        });

        assertEquals("Email address already in use", exception.getMessage());

        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
        verify(notificationService, never()).sendSystemNotification(any(), anyMap());
    }
}