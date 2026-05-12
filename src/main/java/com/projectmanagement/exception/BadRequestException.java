package com.projectmanagement.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a bad request is made
 */
public class BadRequestException extends ApplicationException {
    public BadRequestException(String message) {
        super(message, "BAD_REQUEST", HttpStatus.BAD_REQUEST.value());
    }

    public BadRequestException(String message, String details) {
        super(message + ": " + details, "BAD_REQUEST", HttpStatus.BAD_REQUEST.value());
    }
}

