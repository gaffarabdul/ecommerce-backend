package com.ga.ecommercebe.service;

import com.ga.ecommercebe.model.Category;
import com.ga.ecommercebe.model.Product;

import java.util.List;
import java.util.NoSuchElementException;

public interface CategoryService {
    Category createCategory(String categoryTitle);
    List<Product> getProductsInCategory(String category) throws NoSuchElementException;
    List<Category> getAllCategories() throws NullPointerException;
}
