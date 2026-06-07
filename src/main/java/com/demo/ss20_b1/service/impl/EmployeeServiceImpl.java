package com.demo.ss20_b1.service.impl;

import com.demo.ss20_b1.exception.AuthException;
import com.demo.ss20_b1.model.dto.response.EmployeeProfileResponse;
import com.demo.ss20_b1.model.entity.Employee;
import com.demo.ss20_b1.model.entity.Role;
import com.demo.ss20_b1.security.principal.CustomUserDetails;
import com.demo.ss20_b1.service.EmployeeService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    @Override
    public EmployeeProfileResponse getCurrentProfile() {
        Employee employee = getCurrentEmployee();
        return new EmployeeProfileResponse(
                employee.getId(),
                employee.getUsername(),
                employee.isActive(),
                employee.getRoles().stream()
                        .map(Role::getName)
                        .sorted()
                        .collect(Collectors.toList())
        );
    }

    private Employee getCurrentEmployee() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new AuthException("Tai khoan chua duoc xac thuc");
        }
        return userDetails.getEmployee();
    }
}
