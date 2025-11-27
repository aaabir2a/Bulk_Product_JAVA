package com.enterprise.productupload.controller;

import com.enterprise.productupload.dto.request.AuthRequest;
import com.enterprise.productupload.dto.request.RegisterRequest;
import com.enterprise.productupload.dto.response.AuthResponse;
import com.enterprise.productupload.service.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for authentication operations.
 * Handles user registration and login.
 * 
 * @author Enterprise Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User authentication and registration APIs")
public class AuthController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
    private final AuthenticationService authenticationService;
    
    /**
     * Register a new user.
     * 
     * @param request registration request
     * @return authentication response with JWT token
     */
    @PostMapping("/register")
    @Operation(
        summary = "Register new user",
        description = "Create a new user account and receive JWT authentication token"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "User registered successfully",
            content = @Content(schema = @Schema(implementation = AuthResponse.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid input or username/email already exists"
        )
    })
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        logger.info("Registration request received for username: {}", request.getUsername());
        
        AuthResponse response = authenticationService.register(request);
        
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    
    /**
     * Authenticate user and get JWT token.
     * 
     * @param request authentication request
     * @return authentication response with JWT token
     */
    @PostMapping("/login")
    @Operation(
        summary = "User login",
        description = "Authenticate user credentials and receive JWT token"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Login successful",
            content = @Content(schema = @Schema(implementation = AuthResponse.class))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Invalid credentials"
        )
    })
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        logger.info("Login request received for username: {}", request.getUsername());
        
        AuthResponse response = authenticationService.login(request);
        
        return ResponseEntity.ok(response);
    }
}
