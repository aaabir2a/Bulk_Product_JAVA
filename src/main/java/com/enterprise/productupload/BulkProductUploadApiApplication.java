package com.enterprise.productupload;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Main application class for Bulk Product Upload API.
 * 
 * Enterprise-grade Spring Boot application featuring:
 * - JWT-based authentication
 * - Bulk product upload with multipart file handling
 * - Filesystem-based product storage
 * - RESTful API design
 * - Comprehensive error handling
 * - OpenAPI documentation
 * 
 * @author Enterprise Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableConfigurationProperties
@OpenAPIDefinition(
    info = @Info(
        title = "Bulk Product Upload API",
        version = "1.0.0",
        description = "Enterprise REST API for bulk product upload with JWT authentication. " +
                     "Supports multiple product images with metadata in a single request, " +
                     "filesystem-based storage, and public image serving.",
        contact = @Contact(
            name = "Enterprise Backend Team",
            email = "backend@enterprise.com"
        ),
        license = @License(
            name = "Internal Use Only",
            url = "https://www.enterprise.com/license"
        )
    ),
    servers = {
        @Server(
            url = "http://localhost:8080",
            description = "Development Server"
        ),
        @Server(
            url = "https://api.enterprise.com",
            description = "Production Server"
        )
    }
)
@SecurityScheme(
    name = "Bearer Authentication",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    scheme = "bearer",
    description = "Enter JWT token obtained from /api/v1/auth/login or /api/v1/auth/register"
)
public class BulkProductUploadApiApplication {
    
    /**
     * Main entry point.
     * 
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(BulkProductUploadApiApplication.class, args);
    }
}
