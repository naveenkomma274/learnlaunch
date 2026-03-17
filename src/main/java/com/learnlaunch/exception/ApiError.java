package com.learnlaunch.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Standard error response shape returned for ALL errors.
 *
 * {
 *   "status": 400,
 *   "error": "Bad Request",
 *   "message": "Email already registered",
 *   "path": "/api/auth/register",
 *   "timestamp": "2026-02-26T10:30:00"
 * }
 */
@Data
@Builder
public class ApiError {

    private int status;
    private String error;
    private String message;
    private String path;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}