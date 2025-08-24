package com.ga.ecommercebe.service;

import com.ga.ecommercebe.dto.product.CreateProductRequestDto;
import com.ga.ecommercebe.dto.product.UpdateProductRequestDto;
import com.ga.ecommercebe.exception.ProductNotFoundException;
import com.ga.ecommercebe.model.Category;
import com.ga.ecommercebe.model.Product;
import org.springframework.data.domain.Page;

public interface ProductService {
    Product getSingleProduct(Long id) throws ProductNotFoundException;
    Page<Product> getAllProducts(int pageNumber, int pageSize, String fieldName) throws ProductNotFoundException;
    Product createProduct(Long id, String title, String description, Double price, String category, String imageUrl);
    Product createProduct(Long id, String title, String description, Double price, Category category, String imageUrl);
    Product createProduct(CreateProductRequestDto request);
    Product deleteProduct(Long id) throws ProductNotFoundException;
    Product updateProduct(Long id, String title, String description, Double price, Category category, String imageUrl) throws ProductNotFoundException;
    Product updateProduct(Long id, UpdateProductRequestDto request) throws ProductNotFoundException;
    Page<Product> searchProducts(String keyword, int pageNumber, int pageSize);
    Page<Product> getProductsByCategory(Long categoryId, int pageNumber, int pageSize);
    //Product[] getAllProducts();
}
