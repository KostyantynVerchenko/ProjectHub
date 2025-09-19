package com.example.projecthub.services;

import com.example.projecthub.entities.Role;
import com.example.projecthub.entities.User;
import com.example.projecthub.repositories.RoleRepository;
import com.example.projecthub.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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

    public User updateUser(User user, String displayName, String bio) {
        user.setDisplayName(displayName);
        user.setBio(bio);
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
}
