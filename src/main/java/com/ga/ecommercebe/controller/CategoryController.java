package com.ga.ecommercebe.controller;

import com.ga.ecommercebe.exception.CategoryNotFoundException;
import com.ga.ecommercebe.model.Category;
import com.ga.ecommercebe.model.Product;
import com.ga.ecommercebe.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@Slf4j
public class CategoryController {
      //Implementing 2 Category APIs
    //Get in a Category
    //get All categories

    //Object of CategoryService
    //This now has dependency on the CategoryService
    private CategoryService categoryService;

    public CategoryController(@Qualifier("selfCategoryService") CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping("")
    public ResponseEntity<Category> createCategory(@RequestBody Category category) {
        log.info("Creating category with title: {}", category.getTitle());
        Category newCreatedCategory = categoryService.createCategory(category.getTitle());
        log.info("Category created successfully with title: {}", category.getTitle());
        return new ResponseEntity<>(newCreatedCategory, HttpStatus.CREATED);
    }

    @GetMapping("")
    public ResponseEntity<List<Category>> getAllCategories() {
        log.info("Getting all categories");
        List<Category> allCategories = categoryService.getAllCategories();
        log.info("Found {} categories", allCategories.size());
        return new ResponseEntity<>(allCategories, HttpStatus.OK);
    }

    @GetMapping("/{category}/products")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable("category") String category) throws CategoryNotFoundException {
        log.info("Getting products in category: {}", category);
        List<Product> productsInCategory = categoryService.getProductsInCategory(category);
        log.info("Found {} products in category: {}", productsInCategory.size(), category);
        return new ResponseEntity<>(productsInCategory, HttpStatus.OK);
    }
}
