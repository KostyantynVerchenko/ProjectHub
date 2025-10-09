package com.example.projecthub.role.service;

import com.example.projecthub.role.domain.Role;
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

    public Role findByName(String name) {
        return roleRepository.findByName(name);
    }

    public Set<Role> findByNames(List<String> names) {
        return names.stream()
                .map(roleRepository::findByName)
                .collect(Collectors.toSet());
    }

    public Set<Role> findExistingByNamesOrThrow(Set<String> names) {
        List<Role> found = roleRepository.findAllByNameIn(names);
        if (found.size() != names.size()) {
            Set<String> foundNames = found.stream().map(Role::getName).collect(Collectors.toSet());
            Set<String> missingNames = names.stream().filter(name -> !foundNames.contains(name)).collect(Collectors.toSet());
            throw new IllegalArgumentException("Unknown roles: " + missingNames);
        }

        return new HashSet<>(found);
    }
}
