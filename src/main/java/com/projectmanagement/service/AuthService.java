// src/main/java/com/projectmanagement/service/AuthService.java
package com.projectmanagement.service;

import com.projectmanagement.dto.AuthRequestDTO;
import com.projectmanagement.dto.AuthResponseDTO;
import com.projectmanagement.dto.UserDTO;
import com.projectmanagement.exception.BadRequestException;
import com.projectmanagement.model.Role;
import com.projectmanagement.model.User;
import com.projectmanagement.repo.RoleRepository;
import com.projectmanagement.repo.UserRepository;
import com.projectmanagement.security.JwtTokenProvider;
import com.projectmanagement.utility.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Locale;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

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
        String email = normalizeEmail(dto.getEmail());
        if (userRepo.findByEmail(email).isPresent()) {
            throw new BadRequestException("Email already in use");
        }

        User user = new User();
        user.setFullName(dto.getFullName());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setAddress(dto.getAddress());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setRegisteredAt(LocalDateTime.now());

        Role userRole = roleRepo.findByName(Role.RoleName.ROLE_USER)
            .orElseThrow(() -> new RuntimeException("ROLE_USER not found"));
        user.setRoles(Collections.singleton(userRole));

        userRepo.save(user);

        try {
            emailService.sendEmail(
                user.getEmail(),
                "Welcome to Our App!",
                "Hi " + user.getFullName() + ", your account has been created."
            );
        } catch (RuntimeException ex) {
            logger.warn("User registered but welcome email could not be sent to {}", user.getEmail(), ex);
        }
    }

    /**
     * Authenticate credentials and return a JWT.
     */
    public AuthResponseDTO login(AuthRequestDTO req) {
        // 1) Authenticate and retrieve populated Authentication
        Authentication authentication = authManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                normalizeEmail(req.getEmail()),
                req.getPassword()
            )
        );

        // 2) Generate a token using the Authentication
        String jwt = jwtProvider.generateToken(authentication);

        // 3) Return in response DTO
        return new AuthResponseDTO(jwt);
    }

    private String normalizeEmail(String email) {
        if (!StringUtils.hasText(email)) {
            throw new BadRequestException("Email is required");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
