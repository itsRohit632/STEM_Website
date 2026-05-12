// src/main/java/com/projectmanagement/security/JwtTokenProvider.java
package com.projectmanagement.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration:259200000}")
    private long jwtExpirationMs;

    private Key signingKey;
    private JwtParser jwtParser;

    @PostConstruct
    public void init() {
        byte[] decodedKey = Base64.getDecoder().decode(jwtSecret);
        this.signingKey   = Keys.hmacShaKeyFor(decodedKey);
        this.jwtParser    = Jwts.parserBuilder()
                                 .setSigningKey(signingKey)
                                 .build();
    }

    public String generateToken(Authentication authentication) {
        String subject = authentication.getName();
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtExpirationMs);

        // 1) extract authority strings, e.g. "ROLE_ADMIN"
        List<String> roles = authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toList());

        // 2) build the token, embedding roles as a claim
        return Jwts.builder()
                   .setSubject(subject)
                   .claim("roles", roles)
                   .setIssuedAt(now)
                   .setExpiration(expiry)
                   .signWith(signingKey, SignatureAlgorithm.HS256)
                   .compact();
    }

    public String extractUsername(String token) {
        return jwtParser
            .parseClaimsJws(token)
            .getBody()
            .getSubject();
    }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        Claims claims = jwtParser.parseClaimsJws(token).getBody();
        Object raw = claims.get("roles");
        if (raw instanceof List<?>) {
            return ((List<?>) raw).stream()
                     .filter(o -> o instanceof String)
                     .map(o -> (String) o)
                     .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public boolean validateToken(String token, org.springframework.security.core.userdetails.UserDetails userDetails) {
        try {
            Claims body = jwtParser.parseClaimsJws(token).getBody();
            String username   = body.getSubject();
            Date expiration   = body.getExpiration();
            return username.equals(userDetails.getUsername())
                && expiration.after(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
