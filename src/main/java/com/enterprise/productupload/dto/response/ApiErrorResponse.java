package com.enterprise.productupload.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Standardized API error response DTO.
 * Provides consistent error structure across all endpoints.
 * 
 * @author Enterprise Team
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiErrorResponse {
    
    /**
     * HTTP status code
     */
    private int status;
    
    /**
     * Error type/code
     */
    private String error;
    
    /**
     * Human-readable error message
     */
    private String message;
    
    /**
     * Detailed error description
     */
    private String details;
    
    /**
     * API path where error occurred
     */
    private String path;
    
    /**
     * Timestamp of error
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
    
    /**
     * Validation errors (for field-level errors)
     */
    private List<FieldError> fieldErrors;
    
    /**
     * Trace ID for debugging (optional)
     */
    private String traceId;
    
    /**
     * Inner class for field-level validation errors
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldError {
        /**
         * Field name
         */
        private String field;
        
        /**
         * Rejected value
         */
        private Object rejectedValue;
        
        /**
         * Error message for this field
         */
        private String message;
    }
    
    /**
     * Static factory method for creating error response
     */
    public static ApiErrorResponse of(HttpStatus status, String message, String path) {
        return ApiErrorResponse.builder()
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(path)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * Static factory method with details
     */
    public static ApiErrorResponse of(HttpStatus status, String message, String details, String path) {
        return ApiErrorResponse.builder()
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .details(details)
                .path(path)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
