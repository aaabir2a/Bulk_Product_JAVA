package com.enterprise.productupload.exception;

/**
 * Exception thrown when a product is not found.
 * Indicates the requested product does not exist in the storage.
 * 
 * @author Enterprise Team
 * @version 1.0
 */
public class ProductNotFoundException extends RuntimeException {
    
    private final String productId;
    
    public ProductNotFoundException(String productId) {
        super(String.format("Product not found with ID: %s", productId));
        this.productId = productId;
    }
    
    public ProductNotFoundException(String productId, String message) {
        super(message);
        this.productId = productId;
    }
    
    public ProductNotFoundException(String productId, Throwable cause) {
        super(String.format("Product not found with ID: %s", productId), cause);
        this.productId = productId;
    }
    
    public String getProductId() {
        return productId;
    }
}
