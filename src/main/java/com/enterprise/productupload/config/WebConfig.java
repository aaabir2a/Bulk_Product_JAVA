package com.enterprise.productupload.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC configuration.
 * Configures CORS, resource handlers, and other web-related settings.
 * 
 * @author Enterprise Team
 * @version 1.0
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Value("${security.allowed-origins:http://localhost:3000,http://localhost:8080}")
    private String[] allowedOrigins;
    
    @Value("${security.allowed-methods:GET,POST,PUT,DELETE,OPTIONS}")
    private String[] allowedMethods;
    
    @Value("${storage.location:./storage/products}")
    private String storageLocation;
    
    /**
     * Configure CORS mappings.
     * Allows cross-origin requests from configured origins.
     * 
     * @param registry CORS registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods(allowedMethods)
                .allowedHeaders("*")
                .exposedHeaders("Authorization", "Content-Type")
                .allowCredentials(true)
                .maxAge(3600);
    }
    
    /**
     * Configure resource handlers for serving static files.
     * This enables direct access to product images via URLs.
     * 
     * @param registry resource handler registry
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Ensure storage location ends with /
        String location = storageLocation.endsWith("/") ? storageLocation : storageLocation + "/";
        
        // Map /products/** URLs to the physical storage location
        registry.addResourceHandler("/api/v1/products/**")
                .addResourceLocations("file:" + location)
                .setCachePeriod(3600);
    }
}
