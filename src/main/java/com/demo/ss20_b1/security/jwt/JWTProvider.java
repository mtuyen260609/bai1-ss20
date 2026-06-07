package com.demo.ss20_b1.security.jwt;

import com.demo.ss20_b1.model.entity.Employee;
import com.demo.ss20_b1.model.entity.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class JWTProvider {
    @Value("${jwt-secret}")
    private String jwtSecret;

    @Value("${jwt-expired}")
    private long accessTokenExpiration;

    @Value("${jwt-refresh-expired}")
    private long refreshTokenExpiration;

    public String generateAccessToken(Employee employee) {
        List<String> roles = employee.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList());

        return buildToken(employee, accessTokenExpiration, roles);
    }

    public String generateRefreshToken(Employee employee) {
        return buildToken(employee, refreshTokenExpiration, List.of());
    }

    public String getUsernameFromToken(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isTokenValid(String token, String username) {
        String tokenUsername = getUsernameFromToken(token);
        return tokenUsername.equals(username) && !isTokenExpired(token);
    }

    public boolean isTokenValid(String token, Employee employee) {
        String username = getUsernameFromToken(token);
        return username.equals(employee.getUsername()) && !isTokenExpired(token);
    }

    public boolean validateToken(String token) {
        extractClaim(token, Claims::getSubject);
        return true;
    }

    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private String buildToken(Employee employee, long expiration, List<String> roles) {
        Date now = new Date();
        Date expiredAt = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(employee.getUsername())
                .claim("employeeId", employee.getId())
                .claim("roles", roles)
                .issuedAt(now)
                .expiration(expiredAt)
                .signWith(getSignInKey())
                .compact();
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claimsResolver.apply(claims);
    }

    private SecretKey getSignInKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }
}

