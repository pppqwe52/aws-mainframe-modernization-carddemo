package com.carddemo.exception;

/**
 * ResourceNotFoundException
 * 
 * Exception thrown when a requested resource is not found
 * Results in HTTP 404 Not Found response
 * 
 * Requirements: 5.3
 */
public class ResourceNotFoundException extends RuntimeException {
    
    /**
     * Constructor with message
     * 
     * @param message Error message
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    /**
     * Constructor with message and cause
     * 
     * @param message Error message
     * @param cause Underlying cause
     */
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
