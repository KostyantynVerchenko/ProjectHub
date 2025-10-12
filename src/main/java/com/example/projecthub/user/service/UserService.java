package com.example.projecthub.user.service;

import com.example.projecthub.role.domain.Role;
import com.example.projecthub.notification.service.NotificationService;
import com.example.projecthub.role.domain.RoleName;
import com.example.projecthub.role.service.RoleService;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.role.repository.RoleRepository;
import com.example.projecthub.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;

    public UserService(UserRepository userRepository, RoleService roleService, PasswordEncoder passwordEncoder, NotificationService notificationService) {
        this.userRepository = userRepository;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
        this.notificationService = notificationService;
    }

    private String cleanOrNull(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }

        return s.trim();
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }

    @Transactional
    public User updateUser(User user, String displayName, String bio, String firstName, String lastName) {

        String oldDisplayName = user.getDisplayName();
        String oldBio = user.getBio();
        String oldFirstName = user.getFirstName();
        String oldLastName = user.getLastName();

        user.setDisplayName(cleanOrNull(displayName));
        user.setBio(cleanOrNull(bio));
        user.setFirstName(cleanOrNull(firstName));
        user.setLastName(cleanOrNull(lastName));
        User updatedUser = userRepository.save(user);

        List<String> changed = new ArrayList<>();
        if (!Objects.equals(oldDisplayName, user.getDisplayName())) {
            changed.add("displayName");
        }
        if (!Objects.equals(oldBio, user.getBio())) {
            changed.add("bio");
        }
        if (!Objects.equals(oldFirstName, user.getFirstName())) {
            changed.add("firstName");
        }
        if (!Objects.equals(oldLastName, user.getLastName())) {
            changed.add("lastName");
        }

        if (!changed.isEmpty()) {
            notificationService.sendSystemNotification(user, Map.of(
                    "event", "PROFILE_UPDATED",
                    "by_self", true,
                    "fields", changed
            ));
        }

        return updatedUser;
    }

    @Transactional
    public User updateUserByAdmin(User user, String email, String displayName, String bio, String firstName, String lastName) {

        String normalizedEmail = normalizeEmail(email);

        if (normalizedEmail == null || normalizedEmail.isBlank()) {
            throw new IllegalArgumentException("Invalid email address");
        }

        if (!user.getEmail().equalsIgnoreCase(normalizedEmail) &&
                userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email already in use: " + normalizedEmail);
        }

        String oldEmail = user.getEmail();
        String oldDisplayName = user.getDisplayName();
        String oldBio = user.getBio();
        String oldFirstName = user.getFirstName();
        String oldLastName = user.getLastName();

        user.setEmail(normalizedEmail);
        user.setDisplayName(cleanOrNull(displayName));
        user.setBio(cleanOrNull(bio));
        user.setFirstName(cleanOrNull(firstName));
        user.setLastName(cleanOrNull(lastName));

        User savedUser = userRepository.save(user);

        List<String> changed = new ArrayList<>();
        if (!Objects.equals(oldEmail, savedUser.getEmail())) {
            changed.add("email");
        }
        if (!Objects.equals(oldDisplayName, savedUser.getDisplayName())) {
            changed.add("displayName");
        }
        if (!Objects.equals(oldBio, savedUser.getBio())) {
            changed.add("bio");
        }
        if (!Objects.equals(oldFirstName, savedUser.getFirstName())) {
            changed.add("firstName");
        }
        if (!Objects.equals(oldLastName, savedUser.getLastName())) {
            changed.add("lastName");
        }

        if (!changed.isEmpty()) {
            notificationService.sendSystemNotification(savedUser, Map.of(
                    "event", "PROFILE_UPDATED",
                    "by_admin", true,
                    "fields", changed
            ));
        }

        return savedUser;
    }

    public void registerUser(String email, String password, String firstName, String lastName, String displayName) {

        String normalizedEmail = normalizeEmail(email);

        if (normalizedEmail == null || normalizedEmail.isBlank()) {
            throw new IllegalArgumentException("Invalid email address");
        }

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email address already in use");
        }

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setFirstName(cleanOrNull(firstName));
        user.setLastName(cleanOrNull(lastName));
        user.setDisplayName(cleanOrNull(displayName));
        user.setActive(true);
        user.setEmailVerified(false);

        Role role = roleService.findByName(RoleName.ROLE_USER);

        user.getRoles().add(role);

        userRepository.save(user);

        notificationService.sendSystemNotification(user, Map.of(
                "event", "USER_REGISTERED",
                "email", user.getEmail()
        ));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User findById(long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Transactional
    public void updateRoleForUser(User user, Set<Role> roles) {
        Set<String> oldRoles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        user.setRoles(roles);
        userRepository.save(user);

        Set<String> newRoles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        notificationService.sendSystemNotification(user, Map.of(
                "event", "ROLES_UPDATED",
                "old_roles", oldRoles,
                "new_roles", newRoles
        ));
    }

    @Transactional
    public void deleteUserById(long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setDeletedAt(LocalDateTime.now());
        user.setActive(false);

        userRepository.save(user);
    }
}
