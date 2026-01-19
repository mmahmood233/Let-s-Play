package com.letsplay.exception;

/**
 * Exception thrown when user is not authorized to perform an action
 * Returns 403 status code
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
