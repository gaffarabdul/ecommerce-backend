package com.ga.ecommercebe.service.impl;

import com.ga.ecommercebe.model.Category;
import com.ga.ecommercebe.model.Product;
import com.ga.ecommercebe.repository.CategoryRepository;
import com.ga.ecommercebe.repository.ProductRepository;
import com.ga.ecommercebe.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service("selfCategoryService")
@Slf4j
public class SelfCategoryService implements CategoryService {

    private ProductRepository productRepository;
    private CategoryRepository categoryRepository;

    public SelfCategoryService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Category createCategory(String categoryTitle) {
        log.info("Creating category with title: {}", categoryTitle);
        Category category = new Category();
        category.setTitle(categoryTitle);

        //Saving the Category in the repository as well as returning it in the same command.
        Category savedCategory = categoryRepository.save(category);
        log.info("Category created successfully with title: {}", categoryTitle);
        return savedCategory;
    }

    @Override
    public List<Product> getProductsInCategory(String categoryTitle) throws NoSuchElementException {
        log.info("Getting products in category: {}", categoryTitle);
        Optional<Category> category;
        Optional<List<Product>> productsInCategory;
        try {
            category = categoryRepository.findByTitle(categoryTitle);
            if (category.isEmpty()) {
                log.warn("Category not found: {}", categoryTitle);
                throw new NoSuchElementException("No products found under " + categoryTitle);
            }
            productsInCategory = Optional.of(productRepository.getProductByCategoryId(category.get().getId()));
            log.info("Found {} products in category: {}", productsInCategory.get().size(), categoryTitle);
        } catch (NoSuchElementException e) {
            log.error("Error getting products in category: {}", categoryTitle, e);
            throw new NoSuchElementException("No products found under " + categoryTitle);
        }
        return productsInCategory.get();
    }

    @Override
    public List<Category> getAllCategories() throws NullPointerException {
        log.info("Getting all categories");
        Optional<List<Category>> listOfCategories = Optional.of(categoryRepository.findAll());
        if (listOfCategories.get().isEmpty()) {
            log.warn("No categories found in the database");
            throw new NullPointerException("No Categories in the database");
        }
        log.info("Found {} categories", listOfCategories.get().size());
        return listOfCategories.get();
    }
}
