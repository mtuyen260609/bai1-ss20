package com.demo.ss20_b1.repository;

import com.demo.ss20_b1.model.entity.Token;
import com.demo.ss20_b1.model.enums.TokenType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByTokenValue(String tokenValue);

    List<Token> findAllByEmployeeIdAndExpiredFalseAndRevokedFalse(Long employeeId);

    List<Token> findAllByEmployeeIdAndTokenTypeAndExpiredFalseAndRevokedFalse(Long employeeId, TokenType tokenType);
}

