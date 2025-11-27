package com.enterprise.productupload.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for authentication response.
 * Contains JWT token and related information.
 * 
 * @author Enterprise Team
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {
    
    /**
     * JWT access token
     */
    private String token;
    
    /**
     * Token type (always "Bearer")
     */
    @Builder.Default
    private String type = "Bearer";
    
    /**
     * Username of authenticated user
     */
    private String username;
    
    /**
     * Email of authenticated user
     */
    private String email;
    
    /**
     * Token expiration time in milliseconds
     */
    private Long expiresIn;
    
    /**
     * Success message
     */
    private String message;
}
