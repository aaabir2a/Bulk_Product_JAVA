package com.enterprise.productupload.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration properties for file storage.
 * Binds to application.properties with prefix "storage".
 * 
 * @author Enterprise Team
 * @version 1.0
 */
@Configuration
@ConfigurationProperties(prefix = "storage")
@Data
public class StorageProperties {
    
    /**
     * Root location for storing uploaded files
     */
    private String location = "./storage/products";
    
    /**
     * Maximum file size in bytes (default: 10MB)
     */
    private long maxFileSize = 10 * 1024 * 1024;
    
    /**
     * Maximum request size in bytes (default: 50MB)
     */
    private long maxRequestSize = 50 * 1024 * 1024;
    
    /**
     * Allowed file extensions
     */
    private List<String> allowedExtensions = List.of("jpg", "jpeg", "png");
    
    /**
     * Create folders on startup if they don't exist
     */
    private boolean createFoldersOnStartup = true;
}
