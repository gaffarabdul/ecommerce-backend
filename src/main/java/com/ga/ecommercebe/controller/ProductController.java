package com.ga.ecommercebe.controller;


import com.ga.ecommercebe.dto.ErrorResponseDto;
import com.ga.ecommercebe.exception.ProductNotFoundException;
import com.ga.ecommercebe.model.Product;
import com.ga.ecommercebe.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@Slf4j
@Tag(name = "Product", description = "Product management APIs")
public class ProductController {

    private final ProductService productService;

    public ProductController(@Qualifier("selfProductService") ProductService productService) {
        this.productService = productService;
    }

    @Operation(summary = "Create a new product", description = "Creates a new product and returns the created product details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Product successfully created",
                    content = @Content(schema = @Schema(implementation = Product.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access")
    })
    @PostMapping("")
    public ResponseEntity<Product> createProduct(
            @Parameter(description = "Product object to be created", required = true)
            @RequestBody Product product) {
        log.info("Creating product: {}", product);
        Product newCreatedProduct = productService.createProduct(product.getId(),
                product.getTitle(), product.getDescription(),
                product.getPrice(), product.getCategory(),
                product.getImageUrl());
        log.info("Product created successfully: {}", newCreatedProduct);
        return new ResponseEntity<>(
                newCreatedProduct,
                HttpStatus.CREATED
        );
    }

    @Operation(summary = "Get a product by its id", description = "Returns a single product based on its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found the product",
                    content = @Content(schema = @Schema(implementation = Product.class))),
            @ApiResponse(responseCode = "404", description = "Product not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(
            @Parameter(description = "ID of the product to be retrieved", required = true)
            @PathVariable("id") Long id) throws ProductNotFoundException {
        log.info("Getting product with id: {}", id);
        Product p = productService.getSingleProduct(id);
        log.info("Product found: {}", p);
        return new ResponseEntity<>(
                p,
                HttpStatus.OK
        );
    }

    @Operation(summary = "Get all products with pagination", description = "Returns a paginated list of all products")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved paginated products list"),
            @ApiResponse(responseCode = "404", description = "No products found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access")
    })
    @GetMapping(params = {"pageNumber", "pageSize", "fieldName"})
    public ResponseEntity<Page<Product>> getAllProducts(
            @Parameter(description = "Page number (zero-based)", required = true)
            @RequestParam("pageNumber") int pageNumber,
            @Parameter(description = "Number of items per page", required = true)
            @RequestParam("pageSize") int pageSize,
            @Parameter(description = "Field name to sort by", required = true)
            @RequestParam("fieldName") String fieldName
    ) throws ProductNotFoundException {
        log.info("Getting all products with pageNumber: {}, pageSize: {}, fieldName: {}", pageNumber, pageSize, fieldName);
        Page<Product> productList = productService.getAllProducts(pageNumber, pageSize, fieldName);
        log.info("Products found: {}", productList);
        return new ResponseEntity<>(
                productList,
                HttpStatus.OK
        );
    }

    @Operation(summary = "Update an existing product", description = "Updates a product's details based on its ID and returns the updated product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product successfully updated",
                    content = @Content(schema = @Schema(implementation = Product.class))),
            @ApiResponse(responseCode = "404", description = "Product not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @Parameter(description = "ID of the product to be updated", required = true)
            @PathVariable("id") Long id,
            @Parameter(description = "Updated product object", required = true)
            @RequestBody Product product) throws ProductNotFoundException {
        log.info("Updating product with id: {} with product: {}", id, product);
        Product updatedProduct = productService.updateProduct(id,
                product.getTitle(), product.getDescription(),
                product.getPrice(), product.getCategory(),
                product.getImageUrl());
        log.info("Product updated successfully: {}", updatedProduct);
        return new ResponseEntity<>(
                updatedProduct,
                HttpStatus.OK
        );
    }

    @Operation(summary = "Delete a product", description = "Deletes a product based on its ID and returns the deleted product details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Product successfully deleted",
                    content = @Content(schema = @Schema(implementation = Product.class))),
            @ApiResponse(responseCode = "404", description = "Product not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Product> deleteProduct(
            @Parameter(description = "ID of the product to be deleted", required = true)
            @PathVariable("id") Long id) throws ProductNotFoundException {
        log.info("Deleting product with id: {}", id);
        Product deletedProduct = productService.deleteProduct(id);
        log.info("Product deleted successfully: {}", deletedProduct);
        return new ResponseEntity<>(
                deletedProduct,
                HttpStatus.ACCEPTED
        );
    }

    @Operation(summary = "Search products", description = "Search products by keyword in title or description")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products found successfully"),
            @ApiResponse(responseCode = "404", description = "No products found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access")
    })
    @GetMapping("/search")
    public ResponseEntity<Page<Product>> searchProducts(
            @Parameter(description = "Search keyword", required = true)
            @RequestParam("keyword") String keyword,
            @Parameter(description = "Page number (zero-based)")
            @RequestParam(defaultValue = "0") int pageNumber,
            @Parameter(description = "Number of items per page")
            @RequestParam(defaultValue = "10") int pageSize) {
        
        log.info("Searching products with keyword: {}", keyword);
        try {
            Page<Product> products = productService.searchProducts(keyword, pageNumber, pageSize);
            log.info("Found {} products for keyword: {}", products.getTotalElements(), keyword);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            log.error("Error searching products", e);
            throw new RuntimeException(e);
        }
    }
    
    @Operation(summary = "Get products by category", description = "Get all products in a specific category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Category not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access")
    })
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<Product>> getProductsByCategory(
            @Parameter(description = "Category ID", required = true)
            @PathVariable Long categoryId,
            @Parameter(description = "Page number (zero-based)")
            @RequestParam(defaultValue = "0") int pageNumber,
            @Parameter(description = "Number of items per page")
            @RequestParam(defaultValue = "10") int pageSize) {
        
        log.info("Getting products by category: {}", categoryId);
        try {
            Page<Product> products = productService.getProductsByCategory(categoryId, pageNumber, pageSize);
            log.info("Found {} products in category: {}", products.getTotalElements(), categoryId);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            log.error("Error getting products by category", e);
            throw new RuntimeException(e);
        }
    }

    //This method will be invoked whenever there will be a
    //ProductNotFoundException in the call trace
    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleProductNotFoundException(ProductNotFoundException e) {
        ErrorResponseDto errorDTO = new ErrorResponseDto();
        errorDTO.setMessage(e.getMessage());
        return new ResponseEntity<>(
                errorDTO,
                HttpStatus.NOT_FOUND
        );
    }
}