package com.example.authapp.controller;

import com.example.authapp.dto.SigninRequest;
import com.example.authapp.dto.LoginRequest;
import com.example.authapp.dto.UserProfileResponse;
import com.example.authapp.service.AuthService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@Tag(name = "Authentication", description = "Sign-in, login, and user profile endpoints")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Create a user account")
    @PostMapping("/signin")
    public ResponseEntity<?> signin(
            @Valid @RequestBody SigninRequest request) {

        authService.signin(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                    "message", "User created successfully"
                ));
    }

    @Operation(summary = "Log in with username and password")
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @Valid @RequestBody LoginRequest request) {

        authService.login(request);

        return ResponseEntity.ok(Map.of(
                "message", "Login successful"
        ));
    }

    @Operation(summary = "Get a user's profile by username")
    @GetMapping("/users/me")
    public ResponseEntity<UserProfileResponse> getCurrentUser(
            @RequestParam String username) {

        return ResponseEntity.ok(authService.getUserProfile(username));
    }
}