package com.ga.ecommercebe.dto.product;

import com.ga.ecommercebe.dto.category.CategoryDto;
import com.ga.ecommercebe.model.Product;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductDto {
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private CategoryDto category;
    
    public static ProductDto from(Product product) {
        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setTitle(product.getTitle());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice() != null ? BigDecimal.valueOf(product.getPrice()) : null);
        dto.setImageUrl(product.getImageUrl());
        if (product.getCategory() != null) {
            dto.setCategory(CategoryDto.from(product.getCategory()));
        }
        return dto;
    }
}
