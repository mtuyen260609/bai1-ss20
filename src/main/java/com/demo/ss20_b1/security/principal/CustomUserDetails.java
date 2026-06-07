package com.demo.ss20_b1.security.principal;

import com.demo.ss20_b1.model.entity.Employee;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomUserDetails implements UserDetails {
    private Employee employee;
    private List<? extends GrantedAuthority> authorities;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return employee.getPassword();
    }

    @Override
    public String getUsername() {
        return employee.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return employee.isActive();
    }

    @Override
    public boolean isAccountNonLocked() {
        return employee.isActive();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return employee.isActive();
    }

    @Override
    public boolean isEnabled() {
        return employee.isActive();
    }
}
