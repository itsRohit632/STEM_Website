package com.projectmanagement.controller;

import com.projectmanagement.dto.ApiResponseDTO;
import com.projectmanagement.exception.ApplicationException;
import com.projectmanagement.exception.BadRequestException;
import com.projectmanagement.exception.ResourceNotFoundException;
import com.projectmanagement.exception.UnauthorizedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for all REST controllers
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle custom application exceptions
     */
    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleApplicationException(ApplicationException ex) {
        log.error("Application exception: {}", ex.getMessage());

        ApiResponseDTO<?> response = ApiResponseDTO.error(
                ex.getMessage(),
                ex.getErrorCode()
        );

        HttpStatus status = HttpStatus.resolve(ex.getStatusCode());
        return new ResponseEntity<>(response, status != null ? status : HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handle resource not found exceptions
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        log.error("Resource not found: {}", ex.getMessage());

        ApiResponseDTO<?> response = ApiResponseDTO.error(
                ex.getMessage(),
                "RESOURCE_NOT_FOUND"
        );

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    /**
     * Handle unauthorized exceptions
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleUnauthorizedException(UnauthorizedException ex) {
        log.error("Unauthorized access: {}", ex.getMessage());

        ApiResponseDTO<?> response = ApiResponseDTO.error(
                ex.getMessage(),
                ex.getErrorCode()
        );

        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Handle bad request exceptions
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleBadRequestException(BadRequestException ex) {
        log.error("Bad request: {}", ex.getMessage());

        ApiResponseDTO<?> response = ApiResponseDTO.error(
                ex.getMessage(),
                ex.getErrorCode()
        );

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle bad credentials exceptions (authentication failures)
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleBadCredentialsException(BadCredentialsException ex) {
        log.error("Invalid credentials");

        ApiResponseDTO<?> response = ApiResponseDTO.error(
                "Invalid email or password",
                "INVALID_CREDENTIALS"
        );

        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Handle validation errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleValidationException(MethodArgumentNotValidException ex) {
        log.error("Validation error: {}", ex.getMessage());

        Map<String, Object> errors = new HashMap<>();
        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));

        ApiResponseDTO<?> response = ApiResponseDTO.error(
                "Validation failed",
                "VALIDATION_ERROR",
                errors
        );

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle all other exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDTO<?>> handleGlobalException(Exception ex) {
        log.error("Unexpected exception: ", ex);

        // Don't expose internal error details in production
        ApiResponseDTO<?> response = ApiResponseDTO.error(
                "An unexpected error occurred. Please try again later.",
                "INTERNAL_SERVER_ERROR"
        );

        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
