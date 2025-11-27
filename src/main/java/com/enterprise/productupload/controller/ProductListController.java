package com.enterprise.productupload.controller;

import com.enterprise.productupload.dto.response.ProductListResponse;
import com.enterprise.productupload.dto.response.ProductResponse;
import com.enterprise.productupload.service.ProductStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;
import java.util.List;

/**
 * REST Controller for product listing and retrieval.
 * Handles product queries and image serving.
 * 
 * @author Enterprise Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Product Listing", description = "Product retrieval and image serving APIs")
public class ProductListController {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductListController.class);
    
    private final ProductStorageService productStorageService;
    
    /**
     * Get all products.
     * Scans filesystem to dynamically load product entries.
     * 
     * @return list of all products
     */
    @GetMapping
    @Operation(
        summary = "List all products",
        description = "Retrieve all products by scanning the filesystem. " +
                     "Returns product metadata and public image URLs."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Products retrieved successfully",
            content = @Content(schema = @Schema(implementation = ProductListResponse.class))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - valid JWT token required"
        )
    })
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ProductListResponse> getAllProducts() {
        logger.info("Retrieving all products");
        
        List<ProductResponse> products = productStorageService.getAllProducts();
        
        ProductListResponse response = ProductListResponse.builder()
                .totalProducts(products.size())
                .products(products)
                .message(String.format("Retrieved %d products", products.size()))
                .build();
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get product by ID.
     * 
     * @param productId product ID
     * @return product details
     */
    @GetMapping("/{productId}")
    @Operation(
        summary = "Get product by ID",
        description = "Retrieve detailed information about a specific product"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Product found",
            content = @Content(schema = @Schema(implementation = ProductResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Product not found"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized"
        )
    })
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ProductResponse> getProductById(
            @Parameter(description = "Product ID", required = true)
            @PathVariable String productId) {
        
        logger.info("Retrieving product: {}", productId);
        
        ProductResponse product = productStorageService.getProductById(productId);
        
        return ResponseEntity.ok(product);
    }
    
    /**
     * Serve product image file.
     * This endpoint is PUBLIC - no authentication required.
     * Allows direct browser access to product images.
     * 
     * @param productId product ID
     * @return image file as resource
     */
    @GetMapping("/{productId}/image")
    @Operation(
        summary = "Get product image",
        description = "Retrieve product image file. This endpoint is PUBLIC and requires no authentication. " +
                     "Images can be accessed directly in the browser."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Image retrieved successfully",
            content = @Content(mediaType = "image/jpeg")
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Product or image not found"
        )
    })
    public ResponseEntity<Resource> getProductImage(
            @Parameter(description = "Product ID", required = true)
            @PathVariable String productId) {
        
        logger.debug("Serving image for product: {}", productId);
        
        try {
            // Get image path
            Path imagePath = productStorageService.getProductImagePath(productId);
            
            // Load as resource
            Resource resource = new UrlResource(imagePath.toUri());
            
            if (!resource.exists() || !resource.isReadable()) {
                logger.error("Image file not readable: {}", imagePath);
                return ResponseEntity.notFound().build();
            }
            
            // Determine content type from filename
            String filename = imagePath.getFileName().toString();
            String contentType = determineContentType(filename);
            
            // Return image with appropriate headers
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "inline; filename=\"" + filename + "\"")
                    .body(resource);
                    
        } catch (Exception e) {
            logger.error("Error serving image for product {}: {}", productId, e.getMessage(), e);
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Determine content type from filename.
     * 
     * @param filename the filename
     * @return content type
     */
    private String determineContentType(String filename) {
        String lower = filename.toLowerCase();
        
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (lower.endsWith(".png")) {
            return "image/png";
        }
        
        return "application/octet-stream";
    }
}
