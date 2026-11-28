package com.klu.controller;

import com.klu.entity.User;
import com.klu.service.AuthService;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(
            AuthService authService) {

        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody RegisterRequest request) {

        User user =
                authService.register(
                        request.name(),
                        request.email(),
                        request.password()
                );

        return ResponseEntity.ok(
                new RegisterResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getRole()
                )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request) {

        String token =
                authService.login(
                        request.email(),
                        request.password()
                );

        return ResponseEntity.ok(
                new LoginResponse(
                        "Bearer",
                        token
                )
        );
    }

    public record RegisterRequest(
            String name,
            String email,
            String password
    ) {
    }

    public record LoginRequest(
            String email,
            String password
    ) {
    }

    public record RegisterResponse(
            Long id,
            String name,
            String email,
            String role
    ) {
    }

    public record LoginResponse(
            String type,
            String token
    ) {
    }
}