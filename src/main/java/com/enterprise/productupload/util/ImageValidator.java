package com.enterprise.productupload.util;

import com.enterprise.productupload.exception.InvalidImageException;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Utility class for validating uploaded images.
 * 
 * Validation includes:
 * - File type/extension checking
 * - Content type validation
 * - Actual image format verification
 * - File size limits
 * - Image corruption detection
 * 
 * @author Enterprise Team
 * @version 1.0
 */
public class ImageValidator {
    
    private static final Logger logger = LoggerFactory.getLogger(ImageValidator.class);
    
    // Allowed image extensions
    private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(
        Arrays.asList("jpg", "jpeg", "png")
    );
    
    // Allowed MIME types
    private static final Set<String> ALLOWED_MIME_TYPES = new HashSet<>(
        Arrays.asList("image/jpeg", "image/png", "image/jpg")
    );
    
    // Maximum file size: 10MB
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    
    // Minimum file size: 1KB (to prevent empty files)
    private static final long MIN_FILE_SIZE = 1024;
    
    /**
     * Private constructor to prevent instantiation
     */
    private ImageValidator() {
        throw new IllegalStateException("Utility class");
    }
    
    /**
     * Validate uploaded image file.
     * 
     * @param file the uploaded file
     * @throws InvalidImageException if validation fails
     */
    public static void validate(MultipartFile file) {
        String filename = file.getOriginalFilename();
        
        // Check if file is empty
        if (file.isEmpty()) {
            throw new InvalidImageException("File is empty", filename);
        }
        
        // Check file size
        validateFileSize(file, filename);
        
        // Check file extension
        validateExtension(filename);
        
        // Check MIME type
        validateMimeType(file, filename);
        
        // Validate actual image content
        validateImageContent(file, filename);
        
        logger.debug("Image validation passed for file: {}", filename);
    }
    
    /**
     * Validate file size.
     * 
     * @param file the file to validate
     * @param filename the filename for error reporting
     * @throws InvalidImageException if file size is invalid
     */
    private static void validateFileSize(MultipartFile file, String filename) {
        long fileSize = file.getSize();
        
        if (fileSize < MIN_FILE_SIZE) {
            throw new InvalidImageException(
                String.format("File is too small. Minimum size is %d bytes", MIN_FILE_SIZE),
                filename,
                "FILE_TOO_SMALL"
            );
        }
        
        if (fileSize > MAX_FILE_SIZE) {
            throw new InvalidImageException(
                String.format("File is too large. Maximum size is %d bytes (%d MB)", 
                    MAX_FILE_SIZE, MAX_FILE_SIZE / (1024 * 1024)),
                filename,
                "FILE_TOO_LARGE"
            );
        }
    }
    
    /**
     * Validate file extension.
     * 
     * @param filename the filename
     * @throws InvalidImageException if extension is not allowed
     */
    private static void validateExtension(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            throw new InvalidImageException("Filename is empty", filename);
        }
        
        String extension = FilenameUtils.getExtension(filename).toLowerCase();
        
        if (extension.isEmpty()) {
            throw new InvalidImageException(
                "File has no extension",
                filename,
                "MISSING_EXTENSION"
            );
        }
        
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new InvalidImageException(
                String.format("Invalid file extension: %s. Allowed: %s", 
                    extension, ALLOWED_EXTENSIONS),
                filename,
                "INVALID_EXTENSION"
            );
        }
    }
    
    /**
     * Validate MIME type.
     * 
     * @param file the file to validate
     * @param filename the filename for error reporting
     * @throws InvalidImageException if MIME type is not allowed
     */
    private static void validateMimeType(MultipartFile file, String filename) {
        String contentType = file.getContentType();
        
        if (contentType == null || contentType.trim().isEmpty()) {
            throw new InvalidImageException(
                "Content type is missing",
                filename,
                "MISSING_CONTENT_TYPE"
            );
        }
        
        if (!ALLOWED_MIME_TYPES.contains(contentType.toLowerCase())) {
            throw new InvalidImageException(
                String.format("Invalid content type: %s. Allowed: %s", 
                    contentType, ALLOWED_MIME_TYPES),
                filename,
                "INVALID_CONTENT_TYPE"
            );
        }
    }
    
    /**
     * Validate actual image content by attempting to read it.
     * This detects corrupted images or files with fake extensions.
     * 
     * @param file the file to validate
     * @param filename the filename for error reporting
     * @throws InvalidImageException if image content is invalid
     */
    private static void validateImageContent(MultipartFile file, String filename) {
        try {
            BufferedImage image = ImageIO.read(file.getInputStream());
            
            if (image == null) {
                throw new InvalidImageException(
                    "File is not a valid image or is corrupted",
                    filename,
                    "INVALID_IMAGE_CONTENT"
                );
            }
            
            // Additional validation: check image dimensions
            int width = image.getWidth();
            int height = image.getHeight();
            
            if (width <= 0 || height <= 0) {
                throw new InvalidImageException(
                    "Image has invalid dimensions",
                    filename,
                    "INVALID_DIMENSIONS"
                );
            }
            
            // Optional: enforce minimum/maximum dimensions
            // if (width < MIN_WIDTH || height < MIN_HEIGHT) {
            //     throw new InvalidImageException("Image is too small", filename);
            // }
            
            logger.debug("Image content valid: {}x{} pixels", width, height);
            
        } catch (IOException e) {
            throw new InvalidImageException(
                "Failed to read image content: " + e.getMessage(),
                filename,
                "IMAGE_READ_ERROR"
            );
        }
    }
    
    /**
     * Check if file extension is allowed.
     * 
     * @param filename the filename to check
     * @return true if extension is allowed
     */
    public static boolean isAllowedExtension(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            return false;
        }
        String extension = FilenameUtils.getExtension(filename).toLowerCase();
        return ALLOWED_EXTENSIONS.contains(extension);
    }
    
    /**
     * Get allowed extensions.
     * 
     * @return set of allowed extensions
     */
    public static Set<String> getAllowedExtensions() {
        return new HashSet<>(ALLOWED_EXTENSIONS);
    }
    
    /**
     * Get maximum file size.
     * 
     * @return maximum file size in bytes
     */
    public static long getMaxFileSize() {
        return MAX_FILE_SIZE;
    }
}
