package com.example.projecthub.services;

import com.example.projecthub.entities.Role;
import com.example.projecthub.entities.User;
import com.example.projecthub.repositories.RoleRepository;
import com.example.projecthub.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder, NotificationService notificationService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.notificationService = notificationService;
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Transactional
    public void updateUser(User user, String displayName, String bio, String firstName, String lastName) {

        String oldDisplayName = user.getDisplayName();
        String oldBio = user.getBio();
        String oldFirstName = user.getFirstName();
        String oldLastName = user.getLastName();

        user.setDisplayName(displayName);
        user.setBio(bio);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        userRepository.save(user);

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
    }

    @Transactional
    public void updateUserByAdmin(User user, String email, String displayName, String bio, String firstName, String lastName) {
        if (!user.getEmail().equalsIgnoreCase(email) &&
                userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already in use: " + email);
        }

        String oldEmail = user.getEmail();
        String oldDisplayName = user.getDisplayName();
        String oldBio = user.getBio();
        String oldFirstName = user.getFirstName();
        String oldLastName = user.getLastName();

        user.setEmail(email);
        user.setDisplayName(displayName);
        user.setBio(bio);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        userRepository.save(user);

        List<String> changed = new ArrayList<>();
        if (!Objects.equals(oldEmail, user.getEmail())) {
            changed.add("email");
        }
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
                    "by_admin", true,
                    "fields", changed
            ));
        }
    }

    public void registerUser(String email, String password, String firstName, String lastName, String displayName) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email address already in use");
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setDisplayName(displayName);
        user.setActive(true);
        user.setEmailVerified(false);

        Role role = roleRepository.findByName("ROLE_USER");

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
        return userRepository.findById(id);
    }

    @Transactional
    public void updateRoleForUser(User user, Set<Role> roles) {
        Set<String> oldRoles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        user.setRoles(roles);
        userRepository.save(user);

        Set<String> newRoles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        notificationService.sendSystemNotification(user, Map.of(
                "event", "ROLES_UPDATED",
                "old_roles", oldRoles,
                "new_roles", newRoles
        ));
    }

    @Transactional
    public void deleteUserById(long id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("User not found");
        }
        userRepository.deleteById(id);
    }
}
