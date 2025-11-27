package com.enterprise.productupload.model;

/**
 * User role enumeration.
 * Defines the available roles in the system.
 * 
 * @author Enterprise Team
 * @version 1.0
 */
public enum Role {
    /**
     * Standard user with basic permissions
     */
    USER,
    
    /**
     * Administrator with elevated permissions
     */
    ADMIN,
    
    /**
     * System moderator
     */
    MODERATOR
}
