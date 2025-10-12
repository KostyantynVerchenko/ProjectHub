package com.example.projecthub.role.repository;

import com.example.projecthub.role.domain.Role;
import com.example.projecthub.role.domain.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
    List<Role> findAllByNameIn(Set<RoleName> names);
}
