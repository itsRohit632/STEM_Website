package com.projectmanagement.utility;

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
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Base64;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtils {

    @Value("${jwt.secret}")
    private String jwtSecret;  // Base64-encoded 256-bit HS256 key

    private Key signingKey;

    @PostConstruct
    public void init() {
        byte[] decoded = Base64.getDecoder().decode(jwtSecret);
        this.signingKey = new SecretKeySpec(decoded, SignatureAlgorithm.HS256.getJcaName());
    }

    // Generate a token for a successful Authentication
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

    // Extract all claims from the token
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                   .setSigningKey(signingKey)
                   .parseClaimsJws(token)
                   .getBody();
    }

    // Extract a specific claim
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // Extract username (subject)
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Validate token matches the given user and is not expired
    public boolean validateToken(String token, UserDetails userDetails) {
        Claims claims = extractAllClaims(token);
        String username = claims.getSubject();
        Date expiration = claims.getExpiration();
        return username.equals(userDetails.getUsername()) && expiration.after(new Date());
    }
}
