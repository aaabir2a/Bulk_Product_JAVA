package com.enterprise.productupload.util;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Utility class for generating unique product IDs.
 * 
 * Product ID Format: PRD-{timestamp}-{random}
 * Example: PRD-1732701814123-A7B3C9
 * 
 * Features:
 * - Time-based component for natural ordering
 * - Random component for uniqueness
 * - Human-readable prefix
 * - URL-safe characters only
 * 
 * @author Enterprise Team
 * @version 1.0
 */
public class ProductIdGenerator {
    
    private static final String PREFIX = "PRD-";
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int RANDOM_LENGTH = 6;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final AtomicLong COUNTER = new AtomicLong(0);
    
    /**
     * Private constructor to prevent instantiation
     */
    private ProductIdGenerator() {
        throw new IllegalStateException("Utility class");
    }
    
    /**
     * Generate a unique product ID.
     * 
     * @return unique product ID
     */
    public static String generate() {
        long timestamp = Instant.now().toEpochMilli();
        String randomPart = generateRandomString();
        return PREFIX + timestamp + "-" + randomPart;
    }
    
    /**
     * Generate a unique product ID with a custom prefix.
     * 
     * @param customPrefix custom prefix to use
     * @return unique product ID with custom prefix
     */
    public static String generateWithPrefix(String customPrefix) {
        long timestamp = Instant.now().toEpochMilli();
        String randomPart = generateRandomString();
        return customPrefix + timestamp + "-" + randomPart;
    }
    
    /**
     * Generate a unique product ID with sequence number.
     * Useful for guaranteed uniqueness in high-concurrency scenarios.
     * 
     * @return unique product ID with sequence
     */
    public static String generateWithSequence() {
        long timestamp = Instant.now().toEpochMilli();
        long sequence = COUNTER.incrementAndGet();
        String randomPart = generateRandomString();
        return PREFIX + timestamp + "-" + sequence + "-" + randomPart;
    }
    
    /**
     * Generate random alphanumeric string.
     * 
     * @return random string
     */
    private static String generateRandomString() {
        StringBuilder sb = new StringBuilder(RANDOM_LENGTH);
        for (int i = 0; i < RANDOM_LENGTH; i++) {
            sb.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }
    
    /**
     * Validate product ID format.
     * 
     * @param productId product ID to validate
     * @return true if valid format
     */
    public static boolean isValidProductId(String productId) {
        if (productId == null || productId.isEmpty()) {
            return false;
        }
        
        // Check prefix
        if (!productId.startsWith(PREFIX)) {
            return false;
        }
        
        // Check format: PRD-{timestamp}-{random}
        String[] parts = productId.split("-");
        if (parts.length < 3) {
            return false;
        }
        
        // Validate timestamp part is numeric
        try {
            Long.parseLong(parts[1]);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Extract timestamp from product ID.
     * 
     * @param productId product ID
     * @return timestamp in milliseconds, or -1 if invalid
     */
    public static long extractTimestamp(String productId) {
        if (!isValidProductId(productId)) {
            return -1;
        }
        
        String[] parts = productId.split("-");
        try {
            return Long.parseLong(parts[1]);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
