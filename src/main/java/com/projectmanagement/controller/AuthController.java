// src/main/java/com/projectmanagement/controller/AuthController.java
package com.projectmanagement.controller;

import com.projectmanagement.dto.AuthRequestDTO;
import com.projectmanagement.dto.AuthResponseDTO;
import com.projectmanagement.dto.UserDTO;
import com.projectmanagement.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService svc;

    public AuthController(AuthService svc) {
        this.svc = svc;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody UserDTO userDto) {
        svc.register(userDto);
        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequestDTO req) {
        try {
            AuthResponseDTO token = svc.login(req);
            return ResponseEntity.ok(token);
        } catch (BadCredentialsException ex) {
            // explicit 401 on bad credentials
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("Invalid email or password");
        }
    }
}
