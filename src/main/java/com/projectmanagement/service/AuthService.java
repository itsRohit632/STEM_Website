// src/main/java/com/projectmanagement/service/AuthService.java
package com.projectmanagement.service;

import com.projectmanagement.dto.AuthRequestDTO;
import com.projectmanagement.dto.AuthResponseDTO;
import com.projectmanagement.dto.UserDTO;
import com.projectmanagement.model.Role;
import com.projectmanagement.model.User;
import com.projectmanagement.repo.RoleRepository;
import com.projectmanagement.repo.UserRepository;
import com.projectmanagement.security.JwtTokenProvider;
import com.projectmanagement.utility.EmailService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtTokenProvider jwtProvider;
    private final EmailService emailService;

    public AuthService(UserRepository userRepo,
                       RoleRepository roleRepo,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authManager,
                       JwtTokenProvider jwtProvider,
                       EmailService emailService) {
        this.userRepo        = userRepo;
        this.roleRepo        = roleRepo;
        this.passwordEncoder = passwordEncoder;
        this.authManager     = authManager;
        this.jwtProvider     = jwtProvider;
        this.emailService    = emailService;
    }

    /**
     * Register a new user. Enforces unique email and assigns ROLE_USER.
     */
    public void register(UserDTO dto) {
        if (userRepo.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalStateException("Email already in use");
        }

        User user = new User();
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setAddress(dto.getAddress());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setRegisteredAt(LocalDateTime.now());

        Role userRole = roleRepo.findByName(Role.RoleName.ROLE_USER)
            .orElseThrow(() -> new RuntimeException("ROLE_USER not found"));
        user.setRoles(Collections.singleton(userRole));

        userRepo.save(user);

        // Optional welcome email
        emailService.sendEmail(
            user.getEmail(),
            "Welcome to Our App!",
            "Hi " + user.getFullName() + ", your account has been created."
        );
    }

    /**
     * Authenticate credentials and return a JWT.
     */
    public AuthResponseDTO login(AuthRequestDTO req) {
        // 1) Authenticate and retrieve populated Authentication
        Authentication authentication = authManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                req.getEmail(),
                req.getPassword()
            )
        );

        // 2) Generate a token using the Authentication
        String jwt = jwtProvider.generateToken(authentication);

        // 3) Return in response DTO
        return new AuthResponseDTO(jwt);
    }
}
