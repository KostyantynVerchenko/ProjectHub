package com.example.projecthub.web.controllers;

import com.example.projecthub.entities.User;
import com.example.projecthub.entities.Role;
import com.example.projecthub.repositories.RoleRepository;
import com.example.projecthub.services.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class UserController {

    private final RoleRepository roleRepository;
    private UserService userService;

    public UserController(UserService userService, RoleRepository roleRepository) {
        this.userService = userService;
        this.roleRepository = roleRepository;
    }

    private void fillProfileModel(Model model, Principal principal) {
        User user = userService.findByEmail(principal.getName());

        model.addAttribute("email", user.getEmail());
        model.addAttribute("displayName", user.getDisplayName());
        model.addAttribute("firstName", user.getFirstName());
        model.addAttribute("lastName", user.getLastName());
        model.addAttribute("bio", user.getBio());
    }

    private void fillProfileModelByUserId(Long userId, Model model) {
        User user = userService.findById(userId);

        model.addAttribute("email", user.getEmail());
        model.addAttribute("displayName", user.getDisplayName());
        model.addAttribute("firstName", user.getFirstName());
        model.addAttribute("lastName", user.getLastName());
        model.addAttribute("bio", user.getBio());
    }

    @GetMapping("/profile")
    public String profile(Model model, Principal principal) {
        fillProfileModel(model, principal);
        return "profile";
    }

    @GetMapping("/profile/edit")
    public String editProfile(Model model, Principal principal) {
        fillProfileModel(model, principal);
        return "profile_edit";
    }

    @PostMapping("/profile/edit")
    public String editProfile(@RequestParam String displayName,
                              @RequestParam String firstName,
                              @RequestParam String lastName,
                              @RequestParam String bio,
                              Principal principal) {
        User user = userService.findByEmail(principal.getName());
        userService.updateUser(user, displayName, bio, firstName, lastName);
        return "redirect:/profile";
    }

    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public String users(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin_users";
    }

    @PostMapping("/admin/users/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public String roles(@PathVariable Long id,
                        @RequestParam List<String> roles) {

        User user = userService.findById(id);

        Set<Role> roleEntities = roles.stream()
                .map(roleRepository::findByName)
                .collect(Collectors.toSet());

        userService.updateRoleForUser(user, roleEntities);

        return "redirect:/admin/users?saved";
    }

    @GetMapping("/admin/users/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editUser(@PathVariable Long id, Model model) {
        fillProfileModelByUserId(id, model);
        return "admin_user_edit";
    }

    @PostMapping("/admin/users/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editUser(@PathVariable Long id,
                           @RequestParam String email,
                           @RequestParam String displayName,
                           @RequestParam String firstName,
                           @RequestParam String lastName,
                           @RequestParam String bio, RedirectAttributes redirectAttributes) {
        User user = userService.findById(id);
        try {
            userService.updateUserByAdmin(user, email, displayName, bio, firstName, lastName);
            return "redirect:/admin/users?saved";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("message", "Invalid email address");
            return "redirect:/admin/users/" + id + "/edit";
        }
    }

    @PostMapping("/admin/users/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUserById(id);
        return "redirect:/admin/users?deleted";
    }
}
