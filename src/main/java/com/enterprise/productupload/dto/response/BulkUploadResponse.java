package com.enterprise.productupload.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO for bulk upload response.
 * Contains summary of upload operation and individual product results.
 * 
 * @author Enterprise Team
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkUploadResponse {
    
    /**
     * Total number of products attempted to upload
     */
    private int totalUploaded;
    
    /**
     * Number of successfully uploaded products
     */
    private int successCount;
    
    /**
     * Number of failed uploads
     */
    private int failureCount;
    
    /**
     * List of successfully uploaded products
     */
    @Builder.Default
    private List<ProductResponse> products = new ArrayList<>();
    
    /**
     * List of errors encountered during upload
     */
    @Builder.Default
    private List<UploadError> errors = new ArrayList<>();
    
    /**
     * Overall success status
     */
    private boolean success;
    
    /**
     * Additional message
     */
    private String message;
    
    /**
     * Inner class representing upload error details
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UploadError {
        /**
         * Index of the failed product in the request
         */
        private int index;
        
        /**
         * Original filename that failed
         */
        private String filename;
        
        /**
         * Error message
         */
        private String errorMessage;
        
        /**
         * Error code
         */
        private String errorCode;
    }
}
