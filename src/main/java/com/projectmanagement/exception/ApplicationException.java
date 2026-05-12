package com.projectmanagement.exception;

/**
 * Base exception class for all application exceptions
 */
public class ApplicationException extends RuntimeException {
    private final int statusCode;
    private final String errorCode;

    public ApplicationException(String message) {
        super(message);
        this.statusCode = 500;
        this.errorCode = "INTERNAL_SERVER_ERROR";
    }

    public ApplicationException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = "ERROR";
    }

    public ApplicationException(String message, String errorCode, int statusCode) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}

