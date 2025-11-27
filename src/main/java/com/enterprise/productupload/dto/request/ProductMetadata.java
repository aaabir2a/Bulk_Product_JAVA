package com.enterprise.productupload.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

/**
 * DTO for product metadata in bulk upload requests.
 * Each metadata object corresponds to one uploaded image.
 * 
 * @author Enterprise Team
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductMetadata {
    
    @NotBlank(message = "Product name is required")
    @Size(min = 1, max = 200, message = "Product name must be between 1 and 200 characters")
    private String name;
    
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;
    
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Price must have at most 10 integer digits and 2 decimal places")
    private BigDecimal price;
    
    @NotBlank(message = "Category is required")
    @Size(min = 1, max = 100, message = "Category must be between 1 and 100 characters")
    private String category;
    
    /**
     * Optional SKU (Stock Keeping Unit)
     */
    @Size(max = 50, message = "SKU must not exceed 50 characters")
    private String sku;
    
    /**
     * Optional brand name
     */
    @Size(max = 100, message = "Brand must not exceed 100 characters")
    private String brand;
    
    /**
     * Optional weight in kilograms
     */
    @DecimalMin(value = "0.0", message = "Weight must be non-negative")
    private BigDecimal weight;
    
    /**
     * Optional stock quantity
     */
    @Min(value = 0, message = "Stock quantity must be non-negative")
    private Integer stockQuantity;
    
    /**
     * Additional custom attributes
     */
    private Map<String, Object> attributes;
}
