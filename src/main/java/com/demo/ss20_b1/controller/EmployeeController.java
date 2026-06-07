package com.demo.ss20_b1.controller;

import com.demo.ss20_b1.model.dto.response.EmployeeProfileResponse;
import com.demo.ss20_b1.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeService employeeService;

    @GetMapping("/me")
    public ResponseEntity<EmployeeProfileResponse> me() {
        return ResponseEntity.ok(employeeService.getCurrentProfile());
    }
}

