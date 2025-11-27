package com.enterprise.productupload.exception;

/**
 * Exception thrown for authentication failures.
 * Indicates issues with user authentication or authorization.
 * 
 * @author Enterprise Team
 * @version 1.0
 */
public class AuthenticationException extends RuntimeException {
    
    private final String errorCode;
    
    public AuthenticationException(String message) {
        super(message);
        this.errorCode = "AUTHENTICATION_FAILED";
    }
    
    public AuthenticationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "AUTHENTICATION_FAILED";
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}
