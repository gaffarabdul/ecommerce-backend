package com.ga.ecommercebe.service.impl;

import com.ga.ecommercebe.dto.product.CreateProductRequestDto;
import com.ga.ecommercebe.dto.product.UpdateProductRequestDto;
import com.ga.ecommercebe.exception.ProductNotFoundException;
import com.ga.ecommercebe.model.Category;
import com.ga.ecommercebe.model.Product;
import com.ga.ecommercebe.repository.CategoryRepository;
import com.ga.ecommercebe.repository.ProductRepository;
import com.ga.ecommercebe.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service("selfProductService")
@Slf4j
@Transactional // Ensure transactions for DB operations, caching will be outside or after commit depending on setup
public class SelfProductService implements ProductService {

    private static final String PRODUCTS_CACHE_NAME = "products";
    private static final String PRODUCTS_PAGE_CACHE_NAME = "products_page";
    private static final String PRODUCTS_SEARCH_CACHE_NAME = "products_search";
    private static final String PRODUCTS_CATEGORY_CACHE_NAME = "products_category";

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public SelfProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    // Temporarily disabled caching due to serialization issues  
    // @Cacheable(value = PRODUCTS_CACHE_NAME, key = "#id")
    public Product getSingleProduct(Long id) throws ProductNotFoundException {
        log.info("Getting single product with id: {} (cacheable)", id);
        Optional<Product> product = productRepository.findById(id);

        if (product.isPresent()) {
            log.info("Product found with id: {}", id);
            return product.get();
        }

        log.warn("Product not found with id: {}", id);
        throw new ProductNotFoundException("Product not found in our database");
    }

    @Override
    // Temporarily disabled caching due to Page serialization issues with Redis
    // @Cacheable(value = PRODUCTS_PAGE_CACHE_NAME, key = "'page:' + #pageNumber + ':size:' + #pageSize + ':field:' + #fieldName")
    public Page<Product> getAllProducts(int pageNumber, int pageSize, String fieldName) throws ProductNotFoundException {
        log.info("Getting all products with pageNumber: {}, pageSize: {}, fieldName: {} (non-cacheable)", pageNumber, pageSize, fieldName);
        Page<Product> listOfProducts = productRepository.findAll(
                PageRequest.of(
                        pageNumber,
                        pageSize,
                        Sort.by(fieldName).ascending()
                )
        );

        if (!listOfProducts.hasContent()) {
            log.warn("No products found in the database");
            // It's debatable whether to throw an exception for an empty page or return it.
            // For caching, an empty page is a valid cacheable result.
            // throw new ProductNotFoundException("Products not found in our database");
        }

        log.info("Found {} products", listOfProducts.getTotalElements());
        return listOfProducts;
    }

    @Override
    // Temporarily disabled caching due to serialization issues
    // @Caching(
    //     put = { @CachePut(value = PRODUCTS_CACHE_NAME, key = "#result.id") },
    //     evict = {
    //         @CacheEvict(value = PRODUCTS_PAGE_CACHE_NAME, allEntries = true),
    //         @CacheEvict(value = PRODUCTS_SEARCH_CACHE_NAME, allEntries = true),
    //         @CacheEvict(value = PRODUCTS_CATEGORY_CACHE_NAME, allEntries = true)
    //     }
    // )
    public Product createProduct(Long id, String title, String description, Double price, String categoryTitle, String imageUrl) {
        log.info("Creating product with title: {} (cache put/evict)", title);
        Product product = new Product();
        // ID is usually auto-generated, setting it here implies client can suggest ID, which is unusual for create.
        // If ID is null or 0, JPA typically generates it. If an ID is passed, it might try to update.
        // For now, let's assume id parameter is for potential future use or specific scenarios.
        if (id != null) product.setId(id);
        product.setTitle(title);
        product.setDescription(description);
        product.setPrice(price);
        product.setImageUrl(imageUrl);

        Optional<Category> currentCategory = categoryRepository.findByTitle(categoryTitle);

        if (currentCategory.isEmpty()) {
            log.info("Category not found with title: {}. Creating new category.", categoryTitle);
            Category newCategory = new Category();
            newCategory.setTitle(categoryTitle);
            Category newRow = categoryRepository.save(newCategory);
            product.setCategory(newRow);
            log.info("New category created with title: {}", categoryTitle);
        } else {
            product.setCategory(currentCategory.get());
        }

        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with id: {}", savedProduct.getId());
        return savedProduct;
    }

    @Override
    public Product createProduct(Long id, String title, String description, Double price, Category category, String imageUrl) {
        log.info("Creating product with title: {} and provided category (cache put/evict)", title);
        Product product = new Product();
        if (id != null) product.setId(id);
        product.setTitle(title);
        product.setDescription(description);
        product.setPrice(price);
        product.setImageUrl(imageUrl);

        if (category != null && category.getId() != null) {
            // Use the provided category with ID
            Optional<Category> existingCategory = categoryRepository.findById(category.getId());
            if (existingCategory.isPresent()) {
                product.setCategory(existingCategory.get());
                log.info("Using existing category with id: {}", category.getId());
            } else {
                log.warn("Category with id {} not found, creating with title", category.getId());
                Category newCategory = new Category();
                newCategory.setTitle(category.getTitle());
                Category savedCategory = categoryRepository.save(newCategory);
                product.setCategory(savedCategory);
            }
        } else if (category != null && category.getTitle() != null) {
            // Fallback to title lookup (with duplicate handling)
            return createProduct(id, title, description, price, category.getTitle(), imageUrl);
        } else {
            throw new IllegalArgumentException("Category must be provided");
        }

        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with id: {}", savedProduct.getId());
        return savedProduct;
    }

    @Override
    @Caching(
        put = { @CachePut(value = PRODUCTS_CACHE_NAME, key = "#id") },
        evict = {
            @CacheEvict(value = PRODUCTS_PAGE_CACHE_NAME, allEntries = true),
            @CacheEvict(value = PRODUCTS_SEARCH_CACHE_NAME, allEntries = true),
            @CacheEvict(value = PRODUCTS_CATEGORY_CACHE_NAME, allEntries = true)
        }
    )
    public Product deleteProduct(Long id) throws ProductNotFoundException {
        log.info("Soft deleting product with id: {} (cache put/evict)", id);
        Product productToDelete = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id + " for delete"));

        productToDelete.setDeleted(true); // Soft delete
        Product deletedProduct = productRepository.save(productToDelete);
        log.info("Product soft deleted successfully with id: {}", id);
        return deletedProduct;
    }

    @Override
    @Caching(
        put = { @CachePut(value = PRODUCTS_CACHE_NAME, key = "#id") }, // #result.id might be safer if id can change, but id is param here
        evict = {
            @CacheEvict(value = PRODUCTS_PAGE_CACHE_NAME, allEntries = true),
            @CacheEvict(value = PRODUCTS_SEARCH_CACHE_NAME, allEntries = true),
            @CacheEvict(value = PRODUCTS_CATEGORY_CACHE_NAME, allEntries = true)
        }
    )
    public Product updateProduct(Long id, String title, String description, Double price, Category category, String imageUrl) throws ProductNotFoundException {
        log.info("Updating product with id: {} (cache put/evict)", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id + " for update"));

        product.setTitle(title);
        product.setDescription(description);
        product.setPrice(price);
        product.setCategory(category);
        product.setImageUrl(imageUrl);
        Product updatedProduct = productRepository.save(product);
        log.info("Product updated successfully with id: {}", id);
        return updatedProduct;
    }

    @Override
    // Temporarily disabled caching due to Page serialization issues with Redis
    // @Cacheable(value = PRODUCTS_SEARCH_CACHE_NAME, key = "T(java.util.Objects).hash(#keyword, #pageNumber, #pageSize)")
    public Page<Product> searchProducts(String keyword, int pageNumber, int pageSize) {
        log.info("Searching products with keyword: {} page:{} size:{} (non-cacheable)", keyword, pageNumber, pageSize);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        return productRepository.searchByKeyword(keyword, pageable);
    }

    @Override
    // Temporarily disabled caching due to Page serialization issues with Redis
    // @Cacheable(value = PRODUCTS_CATEGORY_CACHE_NAME, key = "T(java.util.Objects).hash(#categoryId, #pageNumber, #pageSize)")
    public Page<Product> getProductsByCategory(Long categoryId, int pageNumber, int pageSize) {
        log.info("Getting products by category: {} page:{} size:{} (non-cacheable)", categoryId, pageNumber, pageSize);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        return productRepository.findByCategoryId(categoryId, pageable);
    }

    @Override
    public Product createProduct(CreateProductRequestDto request) {
        log.info("Creating product with DTO: {}", request);
        return createProduct(null, request.getTitle(), request.getDescription(), 
                request.getPrice(), request.getCategoryTitle(), request.getImageUrl());
    }

    @Override
    public Product updateProduct(Long id, UpdateProductRequestDto request) throws ProductNotFoundException {
        log.info("Updating product with id: {} using DTO: {}", id, request);
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + request.getCategoryId()));
        return updateProduct(id, request.getTitle(), request.getDescription(), 
                request.getPrice(), category, request.getImageUrl());
    }
}
