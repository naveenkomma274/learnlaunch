package com.learnlaunch.config;

import com.learnlaunch.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * FULL JWT Security Configuration.
 *
 * Circular dependency fix:
 *  - UserDetailsService is NO LONGER defined inline here.
 *  - It now lives in CustomUserDetailsService (@Service),
 *    which is injected here and into JwtAuthFilter independently.
 *
 * Clean dependency graph:
 *   CustomUserDetailsService → UserRepository
 *   JwtAuthFilter            → JwtUtil + CustomUserDetailsService
 *   SecurityConfig           → JwtAuthFilter + CustomUserDetailsService
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final CustomUserDetailsService customUserDetailsService;
    private final AuthEntryPoint              authEntryPoint;          // ← NEW
    private final CustomAccessDeniedHandler   accessDeniedHandler;     // ← NEW

    // ── Security Filter Chain ─────────────────────────────────────────────────

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)

                .headers(headers -> headers
                        .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
                )

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // ── Wire the two exception handlers ──────────────────────────────
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authEntryPoint)       // 401 — not authenticated
                        .accessDeniedHandler(accessDeniedHandler)       // 403 — wrong role
                )

                .authorizeHttpRequests(auth -> auth

                        // ✅ Public — no token needed
                        .requestMatchers(
                                "/api/auth/**",
                                "/h2-console/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // ✅ Public GET — browse without login
                        .requestMatchers(HttpMethod.GET, "/api/courses/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/learning-paths/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/jobs/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/skills/**").permitAll()

                        // 🔐 LEARNER actions
                        // LEARNER
                        .requestMatchers(HttpMethod.POST,   "/api/courses/*/enroll").hasRole("LEARNER")
                        .requestMatchers(HttpMethod.PUT,    "/api/courses/*/progress").hasRole("LEARNER")
                        .requestMatchers(HttpMethod.GET,    "/api/courses/enrollments/me").hasRole("LEARNER")
                        .requestMatchers(HttpMethod.GET,    "/api/applications/me").hasRole("LEARNER")
                        .requestMatchers(HttpMethod.PUT,    "/api/applications/*/withdraw").hasRole("LEARNER")
                        .requestMatchers(HttpMethod.POST,   "/api/jobs/*/apply").hasRole("LEARNER")
                        .requestMatchers(HttpMethod.GET,    "/api/skills/me").hasRole("LEARNER")          // ← ADD
                        .requestMatchers(HttpMethod.POST,   "/api/skills/assign").hasRole("LEARNER")      // ← ADD
                        .requestMatchers(HttpMethod.PUT,    "/api/skills/*/proficiency").hasRole("LEARNER") // ← ADD
                        .requestMatchers(HttpMethod.DELETE, "/api/skills/*/remove").hasRole("LEARNER")    // ← ADD
                        .requestMatchers(HttpMethod.POST,   "/api/certifications").hasRole("LEARNER")     // ← ADD
                        .requestMatchers(HttpMethod.GET,    "/api/certifications/me").hasRole("LEARNER")  // ← ADD

                        // 🔐 MENTOR + ADMIN actions
                        .requestMatchers(HttpMethod.POST, "/api/courses").hasAnyRole("MENTOR", "ADMIN")
                        .requestMatchers(HttpMethod.PUT,  "/api/courses/**").hasAnyRole("MENTOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/learning-paths").hasAnyRole("MENTOR", "ADMIN")
                        .requestMatchers(HttpMethod.PUT,  "/api/learning-paths/**").hasAnyRole("MENTOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/jobs").hasAnyRole("MENTOR", "ADMIN")
                        .requestMatchers(HttpMethod.PUT,  "/api/jobs/**").hasAnyRole("MENTOR", "ADMIN")
                        .requestMatchers(HttpMethod.PUT,  "/api/applications/**").hasAnyRole("MENTOR", "ADMIN")

                        // 🔐 ADMIN only
                        .requestMatchers(HttpMethod.DELETE, "/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/skills").hasRole("ADMIN")

                        // 🔐 Everything else — must be authenticated
                        .anyRequest().authenticated()
                )

                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ── Authentication Provider ───────────────────────────────────────────────

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // ── Authentication Manager ────────────────────────────────────────────────

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // ── Password Encoder ──────────────────────────────────────────────────────

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}