package com.letsplay.exception;

/**
 * Exception thrown when request data is invalid
 * Returns 400 status code
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
