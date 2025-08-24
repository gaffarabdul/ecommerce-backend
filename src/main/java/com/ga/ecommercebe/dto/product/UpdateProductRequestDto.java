package com.ga.ecommercebe.dto.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class UpdateProductRequestDto {
    
    @NotBlank(message = "Product title is required")
    private String title;
    
    @NotBlank(message = "Product description is required")
    private String description;
    
    @NotNull(message = "Product price is required")
    @Positive(message = "Product price must be positive")
    private Double price;
    
    @NotNull(message = "Category ID is required")
    private Long categoryId;
    
    private String imageUrl;
}
