package com.enterprise.productupload.service;

import com.enterprise.productupload.dto.request.ProductMetadata;
import com.enterprise.productupload.dto.response.BulkUploadResponse;
import com.enterprise.productupload.dto.response.ProductResponse;
import com.enterprise.productupload.exception.InvalidImageException;
import com.enterprise.productupload.exception.ProductNotFoundException;
import com.enterprise.productupload.exception.StorageException;
import com.enterprise.productupload.model.Product;
import com.enterprise.productupload.util.FileNameSanitizer;
import com.enterprise.productupload.util.ImageValidator;
import com.enterprise.productupload.util.ProductIdGenerator;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for product storage operations.
 * Handles bulk product upload and retrieval.
 * 
 * Business Logic:
 * 1. Validate each uploaded image
 * 2. Generate unique product ID
 * 3. Create product folder
 * 4. Store image file
 * 5. Store metadata as JSON
 * 6. Generate public URL
 * 
 * @author Enterprise Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class ProductStorageService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductStorageService.class);
    
    private final FileSystemService fileSystemService;
    
    @Value("${app.product-image-url-pattern}")
    private String imageUrlPattern;
    
    @Value("${app.max-products-per-request:100}")
    private int maxProductsPerRequest;
    
    /**
     * Process bulk product upload.
     * 
     * @param files array of image files
     * @param metadataList list of product metadata (one per file)
     * @return bulk upload response with results
     */
    public BulkUploadResponse bulkUpload(MultipartFile[] files, List<ProductMetadata> metadataList) {
        logger.info("Starting bulk upload of {} products", files.length);
        
        // Validate request
        validateBulkUploadRequest(files, metadataList);
        
        // Get current user
        String username = getCurrentUsername();
        
        List<ProductResponse> productsList = new ArrayList<>();
        List<BulkUploadResponse.UploadError> errorsList = new ArrayList<>();
        
        BulkUploadResponse.BulkUploadResponseBuilder responseBuilder = BulkUploadResponse.builder()
                .totalUploaded(files.length)
                .products(productsList)
                .errors(errorsList);
        
        int successCount = 0;
        int failureCount = 0;
        
        // Process each file
        for (int i = 0; i < files.length; i++) {
            MultipartFile file = files[i];
            ProductMetadata metadata = metadataList.get(i);
            
            try {
                // Upload single product
                ProductResponse productResponse = uploadSingleProduct(file, metadata, username);
                productsList.add(productResponse);
                successCount++;
                
                logger.debug("Successfully uploaded product {}/{}: {}", 
                    i + 1, files.length, productResponse.getProductId());
                
            } catch (Exception e) {
                // Log error and continue with next file
                logger.error("Failed to upload product {}/{}: {}", 
                    i + 1, files.length, e.getMessage(), e);
                
                BulkUploadResponse.UploadError error = BulkUploadResponse.UploadError.builder()
                        .index(i)
                        .filename(file.getOriginalFilename())
                        .errorMessage(e.getMessage())
                        .errorCode(extractErrorCode(e))
                        .build();
                
                errorsList.add(error);
                failureCount++;
            }
        }
        
        // Build final response
        responseBuilder
                .successCount(successCount)
                .failureCount(failureCount)
                .success(failureCount == 0)
                .message(String.format("Uploaded %d of %d products successfully", 
                    successCount, files.length));
        
        logger.info("Bulk upload completed: {} success, {} failed", successCount, failureCount);
        
        return responseBuilder.build();
    }
    
    /**
     * Upload a single product.
     * 
     * @param file image file
     * @param metadata product metadata
     * @param username uploader username
     * @return product response
     */
    private ProductResponse uploadSingleProduct(
            MultipartFile file, 
            ProductMetadata metadata, 
            String username) {
        
        // Step 1: Validate image
        ImageValidator.validate(file);
        
        // Step 2: Generate unique product ID
        String productId = ProductIdGenerator.generate();
        
        // Step 3: Create product folder
        Path productFolder = fileSystemService.createProductFolder(productId);
        
        try {
            // Step 4: Prepare image filename
            String originalFilename = file.getOriginalFilename();
            String extension = FileNameSanitizer.getFileExtension(originalFilename);
            String imageFilename = "image." + extension;
            
            // Step 5: Store image file
            Path imagePath = fileSystemService.storeImageFile(productFolder, file, imageFilename);
            
            // Step 6: Build product model
            Product product = buildProduct(productId, metadata, file, imageFilename, username);
            
            // Step 7: Store metadata as JSON
            fileSystemService.storeMetadata(productFolder, product);
            
            // Step 8: Convert to response DTO
            return mapToProductResponse(product);
            
        } catch (Exception e) {
            // Rollback: delete product folder on failure
            try {
                fileSystemService.deleteProductFolder(productId);
            } catch (Exception rollbackError) {
                logger.error("Failed to rollback product folder: {}", rollbackError.getMessage());
            }
            throw e;
        }
    }
    
    /**
     * Get all products by scanning filesystem.
     * 
     * @return list of all products
     */
    public List<ProductResponse> getAllProducts() {
        logger.info("Retrieving all products from filesystem");
        
        List<ProductResponse> products = new ArrayList<>();
        List<Path> productFolders = fileSystemService.listProductFolders();
        
        for (Path productFolder : productFolders) {
            try {
                // Load metadata from each folder
                Product product = fileSystemService.loadMetadata(productFolder);
                ProductResponse response = mapToProductResponse(product);
                products.add(response);
                
            } catch (Exception e) {
                logger.warn("Failed to load product from folder {}: {}", 
                    productFolder.getFileName(), e.getMessage());
                // Continue with next folder
            }
        }
        
        logger.info("Retrieved {} products", products.size());
        return products;
    }
    
    /**
     * Get product by ID.
     * 
     * @param productId product ID
     * @return product response
     * @throws ProductNotFoundException if product not found
     */
    public ProductResponse getProductById(String productId) {
        logger.debug("Retrieving product: {}", productId);
        
        if (!fileSystemService.productFolderExists(productId)) {
            throw new ProductNotFoundException(productId);
        }
        
        Path productFolder = fileSystemService.getProductFolder(productId);
        Product product = fileSystemService.loadMetadata(productFolder);
        
        return mapToProductResponse(product);
    }
    
    /**
     * Get product image path.
     * 
     * @param productId product ID
     * @return path to image file
     * @throws ProductNotFoundException if product not found
     */
    public Path getProductImagePath(String productId) {
        if (!fileSystemService.productFolderExists(productId)) {
            throw new ProductNotFoundException(productId);
        }
        
        Path productFolder = fileSystemService.getProductFolder(productId);
        Path imagePath = fileSystemService.findImageFile(productFolder);
        
        if (imagePath == null) {
            throw new StorageException(
                "Image file not found for product: " + productId,
                "IMAGE_NOT_FOUND"
            );
        }
        
        return imagePath;
    }
    
    /**
     * Delete product.
     * 
     * @param productId product ID
     */
    public void deleteProduct(String productId) {
        logger.info("Deleting product: {}", productId);
        
        if (!fileSystemService.productFolderExists(productId)) {
            throw new ProductNotFoundException(productId);
        }
        
        fileSystemService.deleteProductFolder(productId);
        logger.info("Product deleted successfully: {}", productId);
    }
    
    /**
     * Build Product model from metadata and file info.
     */
    private Product buildProduct(
            String productId,
            ProductMetadata metadata,
            MultipartFile file,
            String imageFilename,
            String username) {
        
        String extension = FileNameSanitizer.getFileExtension(file.getOriginalFilename());
        String imageUrl = generateImageUrl(productId);
        
        Map<String, Object> additionalMetadata = new HashMap<>();
        if (metadata.getSku() != null) {
            additionalMetadata.put("sku", metadata.getSku());
        }
        if (metadata.getBrand() != null) {
            additionalMetadata.put("brand", metadata.getBrand());
        }
        if (metadata.getWeight() != null) {
            additionalMetadata.put("weight", metadata.getWeight());
        }
        if (metadata.getStockQuantity() != null) {
            additionalMetadata.put("stockQuantity", metadata.getStockQuantity());
        }
        if (metadata.getAttributes() != null) {
            additionalMetadata.putAll(metadata.getAttributes());
        }
        
        return Product.builder()
                .productId(productId)
                .name(metadata.getName())
                .description(metadata.getDescription())
                .price(metadata.getPrice())
                .category(metadata.getCategory())
                .imageFilename(imageFilename)
                .imageExtension(extension)
                .imageUrl(imageUrl)
                .fileSize(file.getSize())
                .contentType(file.getContentType())
                .uploadedAt(LocalDateTime.now())
                .uploadedBy(username)
                .additionalMetadata(additionalMetadata)
                .build();
    }
    
    /**
     * Map Product model to ProductResponse DTO.
     */
    private ProductResponse mapToProductResponse(Product product) {
        Map<String, Object> additionalMetadata = product.getAdditionalMetadata();
        
        return ProductResponse.builder()
                .productId(product.getProductId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .category(product.getCategory())
                .sku(additionalMetadata != null ? (String) additionalMetadata.get("sku") : null)
                .brand(additionalMetadata != null ? (String) additionalMetadata.get("brand") : null)
                .imageUrl(product.getImageUrl())
                .imageFilename(product.getImageFilename())
                .fileSize(product.getFileSize())
                .contentType(product.getContentType())
                .uploadedAt(product.getUploadedAt())
                .uploadedBy(product.getUploadedBy())
                .attributes(additionalMetadata)
                .build();
    }
    
    /**
     * Generate public image URL for product.
     */
    private String generateImageUrl(String productId) {
        return imageUrlPattern.replace("{productId}", productId);
    }
    
    /**
     * Validate bulk upload request.
     */
    private void validateBulkUploadRequest(MultipartFile[] files, List<ProductMetadata> metadataList) {
        if (files == null || files.length == 0) {
            throw new IllegalArgumentException("No files provided");
        }
        
        if (metadataList == null || metadataList.isEmpty()) {
            throw new IllegalArgumentException("No metadata provided");
        }
        
        if (files.length != metadataList.size()) {
            throw new IllegalArgumentException(
                String.format("Number of files (%d) must match number of metadata entries (%d)", 
                    files.length, metadataList.size())
            );
        }
        
        if (files.length > maxProductsPerRequest) {
            throw new IllegalArgumentException(
                String.format("Maximum %d products allowed per request", maxProductsPerRequest)
            );
        }
    }
    
    /**
     * Get current authenticated username.
     */
    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "anonymous";
    }
    
    /**
     * Extract error code from exception.
     */
    private String extractErrorCode(Exception e) {
        if (e instanceof InvalidImageException) {
            return ((InvalidImageException) e).getErrorCode();
        } else if (e instanceof StorageException) {
            return ((StorageException) e).getErrorCode();
        }
        return "UPLOAD_ERROR";
    }
}
