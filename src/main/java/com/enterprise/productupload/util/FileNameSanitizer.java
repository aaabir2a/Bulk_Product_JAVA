package com.enterprise.productupload.util;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.Normalizer;
import java.util.regex.Pattern;

/**
 * Utility class for sanitizing file names.
 * Prevents path traversal attacks and ensures filesystem compatibility.
 * 
 * Features:
 * - Removes path traversal sequences (.., ./, etc.)
 * - Normalizes Unicode characters
 * - Removes special characters
 * - Ensures safe filename format
 * 
 * @author Enterprise Team
 * @version 1.0
 */
public class FileNameSanitizer {
    
    private static final Logger logger = LoggerFactory.getLogger(FileNameSanitizer.class);
    
    // Pattern for path traversal attempts (../, ..\, ./, etc but not file extensions like .jpeg)
    private static final Pattern PATH_TRAVERSAL_PATTERN = Pattern.compile(".*(\\.\\.[\\\\/]|\\.\\.\\\\|[\\\\/]\\.).*");
    
    // Pattern for invalid filename characters
    private static final Pattern INVALID_CHARS_PATTERN = Pattern.compile("[^a-zA-Z0-9._-]");
    
    // Maximum filename length
    private static final int MAX_FILENAME_LENGTH = 255;
    
    /**
     * Private constructor to prevent instantiation
     */
    private FileNameSanitizer() {
        throw new IllegalStateException("Utility class");
    }
    
    /**
     * Sanitize filename for safe filesystem storage.
     * 
     * @param filename the original filename
     * @return sanitized filename
     * @throws IllegalArgumentException if filename is invalid
     */
    public static String sanitize(String filename) {
        if (StringUtils.isBlank(filename)) {
            throw new IllegalArgumentException("Filename cannot be empty");
        }
        
        // Remove directory paths if present
        String cleanFilename = filename;
        int lastSeparator = Math.max(
            cleanFilename.lastIndexOf('/'),
            cleanFilename.lastIndexOf('\\')
        );
        if (lastSeparator >= 0) {
            cleanFilename = cleanFilename.substring(lastSeparator + 1);
        }
        
        // Check for path traversal attempts
        if (PATH_TRAVERSAL_PATTERN.matcher(cleanFilename).matches()) {
            logger.warn("Potential path traversal attempt detected: {}", filename);
            throw new IllegalArgumentException("Invalid filename: path traversal not allowed");
        }
        
        // Normalize Unicode characters
        cleanFilename = Normalizer.normalize(cleanFilename, Normalizer.Form.NFKD);
        
        // Remove null bytes
        cleanFilename = cleanFilename.replace("\0", "");
        
        // Replace spaces with underscores
        cleanFilename = cleanFilename.replace(" ", "_");
        
        // Remove invalid characters
        cleanFilename = INVALID_CHARS_PATTERN.matcher(cleanFilename).replaceAll("");
        
        // Ensure filename is not too long
        if (cleanFilename.length() > MAX_FILENAME_LENGTH) {
            String extension = getFileExtension(cleanFilename);
            String nameWithoutExtension = removeFileExtension(cleanFilename);
            int maxNameLength = MAX_FILENAME_LENGTH - extension.length() - 1;
            cleanFilename = nameWithoutExtension.substring(0, Math.min(maxNameLength, nameWithoutExtension.length())) 
                    + "." + extension;
        }
        
        // Ensure we still have a valid filename
        if (StringUtils.isBlank(cleanFilename) || cleanFilename.equals(".")) {
            throw new IllegalArgumentException("Invalid filename after sanitization");
        }
        
        logger.debug("Sanitized filename: {} -> {}", filename, cleanFilename);
        return cleanFilename;
    }
    
    /**
     * Extract file extension from filename.
     * 
     * @param filename the filename
     * @return file extension without dot (e.g., "jpg")
     */
    public static String getFileExtension(String filename) {
        if (StringUtils.isBlank(filename)) {
            return "";
        }
        
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < filename.length() - 1) {
            return filename.substring(lastDotIndex + 1).toLowerCase();
        }
        return "";
    }
    
    /**
     * Remove file extension from filename.
     * 
     * @param filename the filename
     * @return filename without extension
     */
    public static String removeFileExtension(String filename) {
        if (StringUtils.isBlank(filename)) {
            return "";
        }
        
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0) {
            return filename.substring(0, lastDotIndex);
        }
        return filename;
    }
    
    /**
     * Check if filename is safe (doesn't contain path traversal sequences).
     * 
     * @param filename the filename to check
     * @return true if filename is safe
     */
    public static boolean isSafeFilename(String filename) {
        if (StringUtils.isBlank(filename)) {
            return false;
        }
        
        return !PATH_TRAVERSAL_PATTERN.matcher(filename).matches()
                && !filename.contains("\0")
                && filename.length() <= MAX_FILENAME_LENGTH;
    }
}
