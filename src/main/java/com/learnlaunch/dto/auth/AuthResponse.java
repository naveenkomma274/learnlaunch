package com.learnlaunch.dto.auth;

import com.learnlaunch.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;           // JWT Bearer token
    private String tokenType;       // Always "Bearer"
    private Long userId;
    private String fullName;
    private String email;
    private Role role;
}