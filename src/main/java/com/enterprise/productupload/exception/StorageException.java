package com.enterprise.productupload.exception;

/**
 * Exception thrown for file storage operations failures.
 * Indicates issues with filesystem operations (I/O errors, permission issues, etc.).
 * 
 * @author Enterprise Team
 * @version 1.0
 */
public class StorageException extends RuntimeException {
    
    private final String errorCode;
    
    public StorageException(String message) {
        super(message);
        this.errorCode = "STORAGE_ERROR";
    }
    
    public StorageException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public StorageException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "STORAGE_ERROR";
    }
    
    public StorageException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}
