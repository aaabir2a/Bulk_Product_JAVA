package com.enterprise.productupload.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO for product list response.
 * Contains list of all products with pagination support.
 * 
 * @author Enterprise Team
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductListResponse {
    
    /**
     * Total number of products
     */
    private int totalProducts;
    
    /**
     * List of products
     */
    @Builder.Default
    private List<ProductResponse> products = new ArrayList<>();
    
    /**
     * Optional message
     */
    private String message;
}
