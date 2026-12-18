package com.devconnect.exception;

/**
 * Exception thrown when creating or updating a resource violates uniqueness or relationship constraints.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
