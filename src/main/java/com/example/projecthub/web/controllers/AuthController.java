package com.example.projecthub.web.controllers;

import com.example.projecthub.config.JwtService;
import com.example.projecthub.services.UserService;
import com.example.projecthub.web.dto.AuthResponse;
import com.example.projecthub.web.dto.LoginRequest;
import com.example.projecthub.web.dto.RegisterRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthController(UserService userService, JwtService jwtService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest registerRequest) {
        try {
            userService.registerUser(registerRequest.getEmail(), registerRequest.getPassword(), registerRequest.firstName, registerRequest.lastName, registerRequest.getDisplayName());

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        var authToken = new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword());
        authenticationManager.authenticate(authToken);

        String token = jwtService.generateToken(loginRequest.getEmail());
        return ResponseEntity.ok(new AuthResponse(token));
    }
}
