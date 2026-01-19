package com.letsplay.exception;

/**
 * Exception thrown when attempting to create a resource that already exists
 * Returns 409 status code
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }

    public DuplicateResourceException(String resource, String field, String value) {
        super(String.format("%s already exists with %s: %s", resource, field, value));
    }
}
