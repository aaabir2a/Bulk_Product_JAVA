package com.enterprise.productupload.exception;

/**
 * Exception thrown when image validation fails.
 * Indicates issues with uploaded image files (format, size, corruption, etc.).
 * 
 * @author Enterprise Team
 * @version 1.0
 */
public class InvalidImageException extends RuntimeException {
    
    private final String filename;
    private final String errorCode;
    
    public InvalidImageException(String message) {
        super(message);
        this.filename = null;
        this.errorCode = "INVALID_IMAGE";
    }
    
    public InvalidImageException(String message, String filename) {
        super(message);
        this.filename = filename;
        this.errorCode = "INVALID_IMAGE";
    }
    
    public InvalidImageException(String message, String filename, String errorCode) {
        super(message);
        this.filename = filename;
        this.errorCode = errorCode;
    }
    
    public InvalidImageException(String message, Throwable cause) {
        super(message, cause);
        this.filename = null;
        this.errorCode = "INVALID_IMAGE";
    }
    
    public InvalidImageException(String message, String filename, Throwable cause) {
        super(message, cause);
        this.filename = filename;
        this.errorCode = "INVALID_IMAGE";
    }
    
    public String getFilename() {
        return filename;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}
