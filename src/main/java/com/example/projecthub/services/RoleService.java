package com.example.projecthub.services;

import com.example.projecthub.entities.Role;
import com.example.projecthub.repositories.RoleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RoleService {
    private RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public Role findByName(String name) {
        return roleRepository.findByName(name);
    }

    public Set<Role> findByNames(List<String> names) {
        return names.stream()
                .map(roleRepository::findByName)
                .collect(Collectors.toSet());
    }
}
