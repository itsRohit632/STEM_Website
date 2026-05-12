// src/main/java/com/projectmanagement/service/CustomUserDetailsService.java
package com.projectmanagement.service;

import com.projectmanagement.model.User;
import com.projectmanagement.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // normalize to lowercase
        String normalized = email.toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(normalized)
                .orElseThrow(() ->
                    new UsernameNotFoundException("User not found with email: " + normalized)
                );

        // map each RoleName enum (already "ROLE_ADMIN"/"ROLE_USER") to GrantedAuthority
        List<GrantedAuthority> authorities = user.getRoles().stream()
            .map(role -> new SimpleGrantedAuthority(role.getName().name()))
            .collect(Collectors.toList());

        // build and return Spring Security's UserDetails
        return new org.springframework.security.core.userdetails.User(
            user.getEmail(),
            user.getPassword(),
            true,   // enabled
            true,   // accountNonExpired
            true,   // credentialsNonExpired
            true,   // accountNonLocked
            authorities
        );
    }
}
