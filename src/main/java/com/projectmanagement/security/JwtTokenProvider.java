package com.projectmanagement.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;


import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret; // Base64-encoded 256-bit key

    private Key signingKey;

    @PostConstruct
    public void init() {
        byte[] decoded = Base64.getDecoder().decode(jwtSecret);
        this.signingKey = new SecretKeySpec(decoded, SignatureAlgorithm.HS256.getJcaName());
    }

    /**
     * Generate a JWT for the given Authentication.
     */
    public String generateToken(Authentication authentication) {
        String subject = authentication.getName();
        Date now = Date.from(ZonedDateTime.now(ZoneId.of("America/New_York")).toInstant());
        Date expiry = Date.from(
            ZonedDateTime.now(ZoneId.of("America/New_York"))
                     .plusDays(3)
                     .toInstant()
        );

        return Jwts.builder()
                   .setSubject(subject)
                   .setIssuedAt(now)
                   .setExpiration(expiry)
                   .signWith(SignatureAlgorithm.HS256, signingKey)
                   .compact();
    }

    /**
     * Extract the username (subject) from the token.
     */
    public String extractUsername(String token) {
        Claims claims = Jwts.parser()
                            .setSigningKey(signingKey)
                            .parseClaimsJws(token)
                            .getBody();
        return claims.getSubject();
    }

    /**
     * Validate that the token is well-formed, unexpired, and matches the user.
     */
    public boolean validateToken(String token, UserDetails userDetails) {
        Claims claims = Jwts.parser()
                            .setSigningKey(signingKey)
                            .parseClaimsJws(token)
                            .getBody();

        String username = claims.getSubject();
        Date expiration = claims.getExpiration();

        return username.equals(userDetails.getUsername()) && expiration.after(new Date());
    }
}
