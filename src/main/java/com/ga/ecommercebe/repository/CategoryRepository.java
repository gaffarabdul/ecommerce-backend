package com.ga.ecommercebe.repository;

import com.ga.ecommercebe.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
//    Category findById(long id);
    Optional<Category> findByTitle(String title);
}
