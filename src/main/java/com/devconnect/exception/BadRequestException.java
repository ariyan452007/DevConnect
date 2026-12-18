package com.devconnect.exception;

/**
 * Exception thrown when a client request contains invalid or missing required data.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
