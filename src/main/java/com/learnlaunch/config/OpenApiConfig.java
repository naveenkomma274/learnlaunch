package com.learnlaunch.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * OpenApiConfig — configures Swagger UI with:
 *  1. API title, description, version
 *  2. JWT Bearer token Authorize button (🔒)
 *  3. Global security requirement — all endpoints show the lock icon
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title       = "LearnLaunch API",
                description = "Learning & Career Development Platform — REST API",
                version     = "v1.0"
        ),
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
        name         = "bearerAuth",
        type         = SecuritySchemeType.HTTP,
        scheme       = "bearer",
        bearerFormat = "JWT",
        in           = SecuritySchemeIn.HEADER,
        description  = "Paste your JWT token here. Get it from POST /api/auth/login or /register"
)
public class OpenApiConfig {
    // No beans needed — annotations do all the work
}