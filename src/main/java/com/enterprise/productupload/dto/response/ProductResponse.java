package com.enterprise.productupload.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO for product response.
 * Contains all product information including public image URL.
 * 
 * @author Enterprise Team
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductResponse {
    
    /**
     * Unique product identifier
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
     * SKU (Stock Keeping Unit)
     */
    private String sku;
    
    /**
     * Brand name
     */
    private String brand;
    
    /**
     * Weight in kilograms
     */
    private BigDecimal weight;
    
    /**
     * Stock quantity
     */
    private Integer stockQuantity;
    
    /**
     * Public URL to access product image
     * Opens directly in browser
     */
    private String imageUrl;
    
    /**
     * Original image filename
     */
    private String imageFilename;
    
    /**
     * File size in bytes
     */
    private Long fileSize;
    
    /**
     * Image content type
     */
    private String contentType;
    
    /**
     * Upload timestamp
     */
    private LocalDateTime uploadedAt;
    
    /**
     * Username of uploader
     */
    private String uploadedBy;
    
    /**
     * Additional custom attributes
     */
    private Map<String, Object> attributes;
}
