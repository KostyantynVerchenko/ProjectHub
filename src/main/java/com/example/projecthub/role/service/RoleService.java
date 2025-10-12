package com.example.projecthub.role.service;

import com.example.projecthub.role.domain.Role;
import com.example.projecthub.role.domain.RoleName;
import com.example.projecthub.role.repository.RoleRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RoleService {
    private RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public Role findByName(RoleName name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("Unknown role: " + name));
    }

    public Set<Role> findByNames(List<RoleName> names) {
        return names.stream()
                .map(this::findByName)
                .collect(Collectors.toCollection(HashSet::new));
    }

    public Set<Role> findExistingByNamesOrThrow(Set<RoleName> names) {
        List<Role> found = roleRepository.findAllByNameIn(names);
        if (found.size() != names.size()) {
            Set<RoleName> foundNames = found.stream().map(Role::getName).collect(Collectors.toSet());
            Set<RoleName> missingNames = names.stream().filter(name -> !foundNames.contains(name)).collect(Collectors.toSet());
            throw new IllegalArgumentException("Unknown roles: " + missingNames);
        }

        return new HashSet<>(found);
    }

    public Set<RoleName> normalizedRoleName(Set<String> rawName) {
        return rawName.stream()
                .map(RoleName::fromString)
                .collect(Collectors.toSet());
    }
}
