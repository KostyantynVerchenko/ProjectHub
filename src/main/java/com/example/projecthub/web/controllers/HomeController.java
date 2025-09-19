package com.example.projecthub.web.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class HomeController {

    @GetMapping("/home")
    public String home(Model model, Principal principal) {
        String email = principal.getName();
        model.addAttribute("email", email);
        model.addAttribute("displayName", email);
        return "home";
    }
}
