package com.enterprise.productupload.controller;

import com.enterprise.productupload.dto.request.ProductMetadata;
import com.enterprise.productupload.dto.response.BulkUploadResponse;
import com.enterprise.productupload.service.ProductStorageService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * REST Controller for bulk product upload.
 * Handles multipart file uploads with product metadata.
 * 
 * @author Enterprise Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Validated
@Tag(name = "Product Upload", description = "Bulk product upload APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class ProductUploadController {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductUploadController.class);
    
    private final ProductStorageService productStorageService;
    private final ObjectMapper objectMapper;
    
    /**
     * Bulk upload products with images and metadata.
     * 
     * @param files array of product images
     * @param metadataJson JSON string containing array of product metadata
     * @return bulk upload response
     */
    @PostMapping(value = "/bulk-upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
        summary = "Bulk upload products",
        description = "Upload multiple products with images and metadata in a single request. " +
                     "Each image must have corresponding metadata. Maximum 100 products per request."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Upload completed (check response for individual product status)",
            content = @Content(schema = @Schema(implementation = BulkUploadResponse.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request (missing files, metadata mismatch, validation errors)"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - valid JWT token required"
        ),
        @ApiResponse(
            responseCode = "413",
            description = "Payload too large"
        )
    })
    public ResponseEntity<BulkUploadResponse> bulkUpload(
            @Parameter(description = "Product images (JPG, PNG)", required = true)
            @RequestPart("files") 
            @NotNull(message = "Files are required") 
            MultipartFile[] files,
            
            @Parameter(
                description = "JSON array of product metadata (one entry per file)",
                required = true,
                example = "[{\"name\":\"Product 1\",\"description\":\"Description\",\"price\":99.99,\"category\":\"Electronics\"}]"
            )
            @RequestParam("metadata") 
            @NotNull(message = "Metadata is required") 
            String metadataJson) {
        
        logger.info("Bulk upload request received: {} files", files.length);
        
        try {
            // Parse metadata JSON
            List<ProductMetadata> metadataList = objectMapper.readValue(
                metadataJson, 
                new TypeReference<List<ProductMetadata>>() {}
            );
            
            // Validate metadata (Jakarta validation happens here)
            // Manual validation trigger if needed
            
            // Process upload
            BulkUploadResponse response = productStorageService.bulkUpload(files, metadataList);
            
            // Return appropriate status based on results
            HttpStatus status = response.getFailureCount() == 0 
                ? HttpStatus.OK 
                : HttpStatus.MULTI_STATUS;
            
            return ResponseEntity.status(status).body(response);
            
        } catch (Exception e) {
            logger.error("Error parsing metadata JSON: {}", e.getMessage(), e);
            throw new IllegalArgumentException("Invalid metadata JSON format: " + e.getMessage());
        }
    }
    
    /**
     * Delete a product by ID.
     * 
     * @param productId product ID
     * @return success response
     */
    @DeleteMapping("/{productId}")
    @Operation(
        summary = "Delete product",
        description = "Delete a product and all its associated data"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "Product deleted successfully"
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
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "Product ID", required = true)
            @PathVariable String productId) {
        
        logger.info("Delete request for product: {}", productId);
        
        productStorageService.deleteProduct(productId);
        
        return ResponseEntity.noContent().build();
    }
}
