package com.ga.ecommercebe.dto.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class CreateProductRequestDto {
    
    @NotBlank(message = "Product title is required")
    private String title;
    
    @NotBlank(message = "Product description is required")
    private String description;
    
    @NotNull(message = "Product price is required")
    @Positive(message = "Product price must be positive")
    private Double price;
    
    @NotBlank(message = "Category title is required")
    private String categoryTitle;
    
    private String imageUrl;
}
