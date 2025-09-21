package com.example.projecthub.services;

import com.example.projecthub.entities.Role;
import com.example.projecthub.entities.User;
import com.example.projecthub.repositories.RoleRepository;
import com.example.projecthub.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Transactional
    public User updateUser(User user, String displayName, String bio, String firstName, String lastName) {
        user.setDisplayName(displayName);
        user.setBio(bio);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        return userRepository.save(user);
    }

    @Transactional
    public User updateUserByAdmin(User user, String email, String displayName, String bio, String firstName, String lastName) {
        if (!user.getEmail().equalsIgnoreCase(email) &&
                userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already in use: " + email);
        }
        user.setEmail(email);
        user.setDisplayName(displayName);
        user.setBio(bio);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        return userRepository.save(user);
    }

    public User registerUser(String email, String password, String firstName, String lastName, String displayName) {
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

        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User findById(long id) {
        return userRepository.findById(id);
    }

    @Transactional
    public User updateRoleForUser(User user, Set<Role> roles) {
        user.setRoles(roles);
        return userRepository.save(user);
    }

    @Transactional
    public void deleteUserById(long id) {
        userRepository.deleteById(id);
    }
}
