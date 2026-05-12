// src/main/java/com/projectmanagement/controller/AuthController.java
package com.projectmanagement.controller;

import com.projectmanagement.dto.ApiResponseDTO;
import com.projectmanagement.dto.AuthRequestDTO;
import com.projectmanagement.dto.AuthResponseDTO;
import com.projectmanagement.dto.UserDTO;
import com.projectmanagement.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Authentication endpoints")
public class AuthController {

    private final AuthService svc;

    public AuthController(AuthService svc) {
        this.svc = svc;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user account with the provided credentials")
    public ResponseEntity<ApiResponseDTO<String>> register(@Valid @RequestBody UserDTO userDto) {
        svc.register(userDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success(null, "User registered successfully"));
    }

    @PostMapping("/login")
    @Operation(summary = "Login user", description = "Authenticates user and returns JWT token")
    public ResponseEntity<ApiResponseDTO<AuthResponseDTO>> login(@Valid @RequestBody AuthRequestDTO req) {
        try {
            AuthResponseDTO token = svc.login(req);
            return ResponseEntity.ok(ApiResponseDTO.success(token, "Login successful"));
        } catch (BadCredentialsException ex) {
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponseDTO.error("Invalid email or password", "INVALID_CREDENTIALS"));
        }
    }
}
