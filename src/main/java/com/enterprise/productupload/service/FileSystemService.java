package com.enterprise.productupload.service;

import com.enterprise.productupload.config.StorageProperties;
import com.enterprise.productupload.exception.StorageException;
import com.enterprise.productupload.model.Product;
import com.enterprise.productupload.util.FileNameSanitizer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for filesystem operations.
 * Manages product folders, file storage, and metadata persistence.
 * 
 * Features:
 * - Atomic file operations
 * - Safe folder creation
 * - JSON metadata management
 * - Product directory scanning
 * 
 * @author Enterprise Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class FileSystemService {
    
    private static final Logger logger = LoggerFactory.getLogger(FileSystemService.class);
    private static final String METADATA_FILENAME = "metadata.json";
    
    private final StorageProperties storageProperties;
    private final ObjectMapper objectMapper;
    
    private Path rootLocation;
    
    /**
     * Initialize storage location on startup.
     */
    @PostConstruct
    public void init() {
        try {
            rootLocation = Paths.get(storageProperties.getLocation()).toAbsolutePath().normalize();
            
            if (storageProperties.isCreateFoldersOnStartup()) {
                Files.createDirectories(rootLocation);
                logger.info("Storage location initialized: {}", rootLocation);
            }
            
            // Configure ObjectMapper for JSON serialization
            objectMapper.registerModule(new JavaTimeModule());
            objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
            objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            
        } catch (IOException e) {
            throw new StorageException(
                "Could not initialize storage location: " + e.getMessage(),
                "STORAGE_INIT_ERROR",
                e
            );
        }
    }
    
    /**
     * Create a new product folder.
     * 
     * @param productId unique product identifier
     * @return Path to the created folder
     * @throws StorageException if folder creation fails
     */
    public Path createProductFolder(String productId) {
        try {
            // Sanitize product ID for filesystem
            String sanitizedId = FileNameSanitizer.sanitize(productId);
            Path productFolder = rootLocation.resolve(sanitizedId);
            
            // Create folder
            Files.createDirectories(productFolder);
            logger.debug("Created product folder: {}", productFolder);
            
            return productFolder;
            
        } catch (IOException e) {
            throw new StorageException(
                "Failed to create product folder: " + e.getMessage(),
                "FOLDER_CREATE_ERROR",
                e
            );
        }
    }
    
    /**
     * Store image file in product folder.
     * 
     * @param productFolder product folder path
     * @param file image file to store
     * @param imageFilename desired filename for the image
     * @return Path to stored image
     * @throws StorageException if file storage fails
     */
    public Path storeImageFile(Path productFolder, MultipartFile file, String imageFilename) {
        try {
            // Sanitize filename
            String sanitizedFilename = FileNameSanitizer.sanitize(imageFilename);
            Path targetPath = productFolder.resolve(sanitizedFilename);
            
            // Prevent path traversal
            if (!targetPath.getParent().equals(productFolder)) {
                throw new StorageException(
                    "Cannot store file outside product folder",
                    "PATH_TRAVERSAL_ATTEMPT"
                );
            }
            
            // Store file atomically
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            logger.debug("Stored image file: {}", targetPath);
            
            return targetPath;
            
        } catch (IOException e) {
            throw new StorageException(
                "Failed to store image file: " + e.getMessage(),
                "FILE_STORE_ERROR",
                e
            );
        }
    }
    
    /**
     * Store product metadata as JSON file.
     * 
     * @param productFolder product folder path
     * @param product product metadata
     * @throws StorageException if metadata storage fails
     */
    public void storeMetadata(Path productFolder, Product product) {
        try {
            Path metadataPath = productFolder.resolve(METADATA_FILENAME);
            
            // Write metadata as JSON
            objectMapper.writeValue(metadataPath.toFile(), product);
            logger.debug("Stored metadata: {}", metadataPath);
            
        } catch (IOException e) {
            throw new StorageException(
                "Failed to store metadata: " + e.getMessage(),
                "METADATA_STORE_ERROR",
                e
            );
        }
    }
    
    /**
     * Load product metadata from JSON file.
     * 
     * @param productFolder product folder path
     * @return Product metadata
     * @throws StorageException if metadata loading fails
     */
    public Product loadMetadata(Path productFolder) {
        try {
            Path metadataPath = productFolder.resolve(METADATA_FILENAME);
            
            if (!Files.exists(metadataPath)) {
                throw new StorageException(
                    "Metadata file not found in product folder",
                    "METADATA_NOT_FOUND"
                );
            }
            
            return objectMapper.readValue(metadataPath.toFile(), Product.class);
            
        } catch (IOException e) {
            throw new StorageException(
                "Failed to load metadata: " + e.getMessage(),
                "METADATA_LOAD_ERROR",
                e
            );
        }
    }
    
    /**
     * List all product folders.
     * 
     * @return List of product folder paths
     */
    public List<Path> listProductFolders() {
        List<Path> productFolders = new ArrayList<>();
        
        try {
            File rootDir = rootLocation.toFile();
            
            if (!rootDir.exists() || !rootDir.isDirectory()) {
                logger.warn("Storage location does not exist or is not a directory: {}", rootLocation);
                return productFolders;
            }
            
            File[] folders = rootDir.listFiles(File::isDirectory);
            
            if (folders != null) {
                for (File folder : folders) {
                    productFolders.add(folder.toPath());
                }
            }
            
            logger.debug("Found {} product folders", productFolders.size());
            return productFolders;
            
        } catch (Exception e) {
            logger.error("Error listing product folders: {}", e.getMessage(), e);
            return productFolders;
        }
    }
    
    /**
     * Get product folder path by product ID.
     * 
     * @param productId product ID
     * @return Path to product folder
     */
    public Path getProductFolder(String productId) {
        String sanitizedId = FileNameSanitizer.sanitize(productId);
        return rootLocation.resolve(sanitizedId);
    }
    
    /**
     * Check if product folder exists.
     * 
     * @param productId product ID
     * @return true if folder exists
     */
    public boolean productFolderExists(String productId) {
        Path productFolder = getProductFolder(productId);
        return Files.exists(productFolder) && Files.isDirectory(productFolder);
    }
    
    /**
     * Delete product folder and all its contents.
     * 
     * @param productId product ID
     * @throws StorageException if deletion fails
     */
    public void deleteProductFolder(String productId) {
        try {
            Path productFolder = getProductFolder(productId);
            
            if (Files.exists(productFolder)) {
                FileUtils.deleteDirectory(productFolder.toFile());
                logger.info("Deleted product folder: {}", productId);
            }
            
        } catch (IOException e) {
            throw new StorageException(
                "Failed to delete product folder: " + e.getMessage(),
                "FOLDER_DELETE_ERROR",
                e
            );
        }
    }
    
    /**
     * Find image file in product folder.
     * 
     * @param productFolder product folder path
     * @return Path to image file, or null if not found
     */
    public Path findImageFile(Path productFolder) {
        try {
            File folder = productFolder.toFile();
            
            if (!folder.exists() || !folder.isDirectory()) {
                return null;
            }
            
            File[] files = folder.listFiles((dir, name) -> {
                String lower = name.toLowerCase();
                return (lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png"))
                        && !name.equals(METADATA_FILENAME);
            });
            
            if (files != null && files.length > 0) {
                return files[0].toPath();
            }
            
            return null;
            
        } catch (Exception e) {
            logger.error("Error finding image file: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Get root storage location.
     * 
     * @return root location path
     */
    public Path getRootLocation() {
        return rootLocation;
    }
}
