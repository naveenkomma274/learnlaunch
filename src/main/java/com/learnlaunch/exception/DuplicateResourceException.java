package com.learnlaunch.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a resource already exists (e.g. duplicate email, duplicate skill).
 * Maps to HTTP 409 Conflict.
 *
 * Usage:
 *   throw new DuplicateResourceException("Email already registered: " + email);
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}