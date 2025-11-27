package com.enterprise.productupload.service;

import com.enterprise.productupload.dto.request.AuthRequest;
import com.enterprise.productupload.dto.request.RegisterRequest;
import com.enterprise.productupload.dto.response.AuthResponse;
import com.enterprise.productupload.exception.AuthenticationException;
import com.enterprise.productupload.model.Role;
import com.enterprise.productupload.model.User;
import com.enterprise.productupload.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Service for user authentication operations.
 * Handles user registration and login.
 * 
 * @author Enterprise Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class AuthenticationService {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    
    /**
     * Register a new user.
     * 
     * @param request registration request
     * @return authentication response with JWT token
     * @throws AuthenticationException if registration fails
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        logger.info("Registering new user: {}", request.getUsername());
        
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AuthenticationException(
                String.format("Username '%s' is already taken", request.getUsername()),
                "USERNAME_EXISTS"
            );
        }
        
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AuthenticationException(
                String.format("Email '%s' is already registered", request.getEmail()),
                "EMAIL_EXISTS"
            );
        }
        
        // Create new user
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .enabled(true)
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .createdAt(LocalDateTime.now())
                .build();
        
        // Save user
        userRepository.save(user);
        logger.info("User registered successfully: {}", user.getUsername());
        
        // Generate JWT token
        String jwtToken = jwtService.generateToken(user);
        
        return AuthResponse.builder()
                .token(jwtToken)
                .type("Bearer")
                .username(user.getUsername())
                .email(user.getEmail())
                .expiresIn(jwtService.getExpirationTime())
                .message("Registration successful")
                .build();
    }
    
    /**
     * Authenticate user and generate JWT token.
     * 
     * @param request authentication request
     * @return authentication response with JWT token
     * @throws AuthenticationException if authentication fails
     */
    @Transactional
    public AuthResponse login(AuthRequest request) {
        logger.info("Login attempt for user: {}", request.getUsername());
        
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );
            
            // Get authenticated user
            User user = (User) authentication.getPrincipal();
            
            // Update last login time
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
            
            // Generate JWT token
            String jwtToken = jwtService.generateToken(user);
            
            logger.info("User logged in successfully: {}", user.getUsername());
            
            return AuthResponse.builder()
                    .token(jwtToken)
                    .type("Bearer")
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .expiresIn(jwtService.getExpirationTime())
                    .message("Login successful")
                    .build();
                    
        } catch (org.springframework.security.core.AuthenticationException e) {
            logger.warn("Login failed for user: {} - {}", request.getUsername(), e.getMessage());
            throw new AuthenticationException(
                "Invalid username or password",
                "INVALID_CREDENTIALS"
            );
        }
    }
    
    /**
     * Validate if username is available.
     * 
     * @param username username to check
     * @return true if available
     */
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }
    
    /**
     * Validate if email is available.
     * 
     * @param email email to check
     * @return true if available
     */
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }
}
