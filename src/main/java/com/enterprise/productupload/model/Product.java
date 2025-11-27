package com.enterprise.productupload.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Product domain model representing a product entity.
 * This is not a JPA entity as products are stored on the filesystem.
 * 
 * Product data structure:
 * - Unique product ID
 * - Product metadata (name, description, price, category)
 * - Image information (filename, URL)
 * - Timestamps for audit trail
 * 
 * @author Enterprise Team
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    
    /**
     * Unique product identifier (e.g., PRD-1732701814123-ABC123)
     */
    private String productId;
    
    /**
     * Product name
     */
    private String name;
    
    /**
     * Product description
     */
    private String description;
    
    /**
     * Product price
     */
    private BigDecimal price;
    
    /**
     * Product category
     */
    private String category;
    
    /**
     * Original image filename
     */
    private String imageFilename;
    
    /**
     * Image file extension (jpg, png, etc.)
     */
    private String imageExtension;
    
    /**
     * Public URL to access the image
     */
    private String imageUrl;
    
    /**
     * File size in bytes
     */
    private Long fileSize;
    
    /**
     * Content type (image/jpeg, image/png)
     */
    private String contentType;
    
    /**
     * Upload timestamp
     */
    @Builder.Default
    private LocalDateTime uploadedAt = LocalDateTime.now();
    
    /**
     * Last modified timestamp
     */
    private LocalDateTime modifiedAt;
    
    /**
     * Username of the user who uploaded the product
     */
    private String uploadedBy;
    
    /**
     * Additional metadata as key-value pairs
     */
    private java.util.Map<String, Object> additionalMetadata;
}
