package com.learnlaunch.service;

import com.learnlaunch.entity.User;
import com.learnlaunch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Custom UserDetailsService — loads user from DB by email.
 *
 * Extracted into its own @Service to avoid a circular dependency:
 *   JwtAuthFilter → UserDetailsService
 *   SecurityConfig → JwtAuthFilter + defines UserDetailsService  ← was the cycle
 *
 * Now the dependency graph is clean:
 *   CustomUserDetailsService → UserRepository
 *   JwtAuthFilter            → CustomUserDetailsService
 *   SecurityConfig           → JwtAuthFilter + CustomUserDetailsService
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with email: " + email));

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                user.isEnabled(),
                true, true, true,
                // ROLE_ prefix required by Spring Security for hasRole() checks
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }
}