package com.demo.ss20_b1.config;

import com.demo.ss20_b1.model.entity.Employee;
import com.demo.ss20_b1.model.entity.Role;
import com.demo.ss20_b1.repository.EmployeeRepository;
import com.demo.ss20_b1.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {
    private final RoleRepository roleRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(createRole("ROLE_ADMIN")));
        Role employeeRole = roleRepository.findByName("ROLE_EMPLOYEE")
                .orElseGet(() -> roleRepository.save(createRole("ROLE_EMPLOYEE")));

        employeeRepository.findByUsername("admin")
                .orElseGet(() -> employeeRepository.save(createEmployee(
                        "admin",
                        "123456",
                        Set.of(adminRole, employeeRole)
                )));

        employeeRepository.findByUsername("employee")
                .orElseGet(() -> employeeRepository.save(createEmployee(
                        "employee",
                        "123456",
                        Set.of(employeeRole)
                )));
    }

    private Role createRole(String roleName) {
        Role role = new Role();
        role.setName(roleName);
        return role;
    }

    private Employee createEmployee(String username, String password, Set<Role> roles) {
        Employee employee = new Employee();
        employee.setUsername(username);
        employee.setPassword(passwordEncoder.encode(password));
        employee.setActive(true);
        employee.setRoles(roles);
        return employee;
    }
}

