package com.learnlaunch.config;

import com.learnlaunch.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Authentication Filter — runs ONCE per request.
 *
 * Flow:
 *  1. Extract "Authorization: Bearer <token>" header
 *  2. Parse and validate the JWT
 *  3. Load user from DB and set authentication in SecurityContext
 *  4. Continue filter chain — Spring Security takes over from here
 *
 * If no token / invalid token → request proceeds unauthenticated.
 * Spring Security then enforces access rules defined in SecurityConfig.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // ── Step 1: Extract Authorization header ─────────────────────────────
        final String authHeader = request.getHeader("Authorization");

        // If no Bearer token, skip — let Spring Security handle as unauthenticated
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // ── Step 2: Extract token (strip "Bearer " prefix) ───────────────────
        final String jwt = authHeader.substring(7);
        final String userEmail;

        try {
            userEmail = jwtUtil.extractEmail(jwt);
        } catch (Exception e) {
            // Malformed / tampered token — proceed as unauthenticated
            filterChain.doFilter(request, response);
            return;
        }

        // ── Step 3: Validate and set authentication ───────────────────────────
        // Only proceed if email extracted AND no existing authentication in context
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);

            if (jwtUtil.isTokenValid(jwt, userDetails)) {
                // Build Spring Security authentication token
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,                           // credentials = null (JWT is stateless)
                                userDetails.getAuthorities()
                        );

                // Attach request details (IP, session info)
                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Set authentication in SecurityContext — user is now authenticated
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // ── Step 4: Continue filter chain ─────────────────────────────────────
        filterChain.doFilter(request, response);
    }
}