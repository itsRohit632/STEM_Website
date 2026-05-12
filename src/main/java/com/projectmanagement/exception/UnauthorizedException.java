package com.projectmanagement.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a user is not authorized to perform an action
 */
public class UnauthorizedException extends ApplicationException {
    public UnauthorizedException(String message) {
        super(message, "UNAUTHORIZED", HttpStatus.UNAUTHORIZED.value());
    }

    public UnauthorizedException(String message, String details) {
        super(message + ": " + details, "UNAUTHORIZED", HttpStatus.UNAUTHORIZED.value());
    }
}

