package com.example.projecthub.user.api;

import com.example.projecthub.user.api.request.AdminUserUpdateRequest;
import com.example.projecthub.user.api.request.UserRolesUpdateRequest;
import com.example.projecthub.user.api.request.UserSelfUpdateRequest;
import com.example.projecthub.user.api.response.UserProfileResponse;
import com.example.projecthub.user.domain.User;
import com.example.projecthub.role.domain.Role;
import com.example.projecthub.role.service.RoleService;
import com.example.projecthub.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Set;
import java.util.stream.Collectors;

import static org.springframework.http.ResponseEntity.ok;

@Validated
@RestController
@RequestMapping("/api")
public class UserController {

    private RoleService roleService;
    private UserService userService;

    public UserController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping("/profile")
    public ResponseEntity<Object> profile(Principal principal) {
        User user = userService.findByEmail(principal.getName());
        UserProfileResponse userProfileDto = new UserProfileResponse(user);

        return ok(userProfileDto);
    }

    @PutMapping("/profile/edit")
    public ResponseEntity<Object> editProfile(@RequestBody @Valid UserSelfUpdateRequest userSelfEditRequest, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        User updatedUser = userService.updateUser(user, userSelfEditRequest.getDisplayName(), userSelfEditRequest.getBio(), userSelfEditRequest.getFirstName(), userSelfEditRequest.getLastName());

        return ok(new UserProfileResponse(updatedUser));
    }

    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> users() {
        var allUsers = userService.getAllUsers();

        return ok(allUsers.stream().map(UserProfileResponse::new).toList());
    }

    @PutMapping("/admin/users/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> roles(@PathVariable Long id,
                                        @RequestBody @Valid UserRolesUpdateRequest updateUserRolesRequest,
                                        Principal principal) {

        Set<String> normalizedRoles = updateUserRolesRequest.getRoles().stream()
                .map(s -> s.trim().toUpperCase())
                .map(s -> {
                    if (s.startsWith("ROLE_")) {
                        return s;
                    }
                    return "ROLE_" + s;
                })
                .collect(Collectors.toSet());

        User user = userService.findById(id);

        Set<Role> roleEntities = roleService.findExistingByNamesOrThrow(normalizedRoles);

        if (principal.getName().equalsIgnoreCase(user.getEmail()) && roleEntities.stream().noneMatch(r -> "ROLE_ADMIN".equals(r.getName()))) {
            return ResponseEntity.status(409).build();
        }

        userService.updateRoleForUser(user, roleEntities);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/admin/users/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> editUser(@PathVariable Long id,
                                           @RequestBody @Valid AdminUserUpdateRequest adminUserEditRequest) {
        User user = userService.findById(id);
        userService.updateUserByAdmin(user, adminUserEditRequest.getEmail(), adminUserEditRequest.getDisplayName(), adminUserEditRequest.getBio(), adminUserEditRequest.getFirstName(), adminUserEditRequest.getLastName());

        return ok(new UserProfileResponse(user));
    }

    @DeleteMapping("/admin/users/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> deleteUser(@PathVariable Long id) {
        userService.deleteUserById(id);
        return ResponseEntity.noContent().build();
    }
}
