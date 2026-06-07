package com.demo.ss20_b1.service.impl;

import com.demo.ss20_b1.exception.AuthException;
import com.demo.ss20_b1.model.dto.request.LoginRequest;
import com.demo.ss20_b1.model.dto.request.RefreshTokenRequest;
import com.demo.ss20_b1.model.dto.response.AuthResponse;
import com.demo.ss20_b1.model.entity.Employee;
import com.demo.ss20_b1.model.entity.Token;
import com.demo.ss20_b1.model.enums.TokenType;
import com.demo.ss20_b1.repository.EmployeeRepository;
import com.demo.ss20_b1.repository.TokenRepository;
import com.demo.ss20_b1.security.jwt.JWTProvider;
import com.demo.ss20_b1.security.principal.CustomUserDetails;
import com.demo.ss20_b1.service.AuthService;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JWTProvider jwtProvider;

    @Transactional
    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        Employee employee = employeeRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AuthException("Invalid username or password"));
        String accessToken = jwtProvider.generateAccessToken(employee);
        String refreshToken = jwtProvider.generateRefreshToken(employee);

        saveToken(employee, accessToken, TokenType.ACCESS);
        saveToken(employee, refreshToken, TokenType.REFRESH);

        return new AuthResponse(accessToken, refreshToken, "Bearer");
    }

    @Transactional
    @Override
    public AuthResponse refresh(RefreshTokenRequest request) {
        Token storedRefreshToken = tokenRepository.findByTokenValue(request.getRefreshToken())
                .filter(token -> token.getTokenType() == TokenType.REFRESH)
                .filter(token -> !token.isExpired())
                .filter(token -> !token.isRevoked())
                .orElseThrow(() -> new AuthException("Refresh token is invalid"));

        String username;
        try {
            username = jwtProvider.getUsernameFromToken(request.getRefreshToken());
        } catch (JwtException | IllegalArgumentException exception) {
            revokeToken(storedRefreshToken);
            throw new AuthException("Refresh token is expired");
        }

        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new AuthException("Employee not found"));

        try {
            if (!jwtProvider.isTokenValid(request.getRefreshToken(), employee)) {
                revokeToken(storedRefreshToken);
                throw new AuthException("Refresh token is expired");
            }
        } catch (JwtException | IllegalArgumentException exception) {
            revokeToken(storedRefreshToken);
            throw new AuthException("Refresh token is expired");
        }

        revokeActiveAccessTokens(employee);
        String newAccessToken = jwtProvider.generateAccessToken(employee);
        saveToken(employee, newAccessToken, TokenType.ACCESS);
        return new AuthResponse(newAccessToken, request.getRefreshToken(), "Bearer");
    }

    @Transactional
    @Override
    public void logout() {
        Employee employee = getCurrentEmployee();
        List<Token> activeTokens = tokenRepository.findAllByEmployeeIdAndExpiredFalseAndRevokedFalse(employee.getId());
        List<Token> revokedTokens = activeTokens.stream()
                .peek(token -> token.setExpired(true))
                .peek(token -> token.setRevoked(true))
                .collect(Collectors.toList());
        tokenRepository.saveAll(revokedTokens);
        SecurityContextHolder.clearContext();
    }

    private void revokeActiveAccessTokens(Employee employee) {
        List<Token> activeAccessTokens = tokenRepository.findAllByEmployeeIdAndTokenTypeAndExpiredFalseAndRevokedFalse(
                employee.getId(),
                TokenType.ACCESS
        );
        List<Token> revokedAccessTokens = activeAccessTokens.stream()
                .peek(token -> token.setExpired(true))
                .peek(token -> token.setRevoked(true))
                .collect(Collectors.toList());
        tokenRepository.saveAll(revokedAccessTokens);
    }

    private void saveToken(Employee employee, String tokenValue, TokenType tokenType) {
        Token token = new Token();
        token.setEmployee(employee);
        token.setTokenValue(tokenValue);
        token.setTokenType(tokenType);
        token.setExpired(false);
        token.setRevoked(false);
        tokenRepository.save(token);
    }

    private void revokeToken(Token token) {
        token.setExpired(true);
        token.setRevoked(true);
        tokenRepository.save(token);
    }

    private Employee getCurrentEmployee() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new AuthException("Tai khoan chua duoc xac thuc");
        }
        return userDetails.getEmployee();
    }
}

