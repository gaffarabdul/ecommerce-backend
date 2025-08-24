package com.ga.ecommercebe.repository;

import com.ga.ecommercebe.model.Product;
import com.ga.ecommercebe.repository.projections.ProductProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    //Hibernate will create a query for us automatically, behind the scenes
    //And we do not have to write a query like below:

    //This will insert product records in my product table
    Product save(Product product);

    //This will return the list of all products
    Page<Product> findAll(Pageable pageable);

    //SELECT * FROM Product WHERE description = xyz (passed argument)
    Product findByDescription(String description);

    //SELECT * FROM Product WHERE title = xyz (passed argument)
    Product findByTitle(String title);

    //SELECT * FROM Product WHERE description = xyz AND title = abc (passed arguments)
    Product findByTitleAndDescription(String title, String description);

    //Implement HQL Query
    @Query("SELECT p FROM Product AS p WHERE p.category.id =:categoryId")
    List<Product> getProductByCategoryId(@Param("categoryId") Long categoryId);

    //Implementing Native Query (SQL)
    @Query(value = "SELECT * FROM product AS p WHERE p.category_id =:categoryId", nativeQuery = true)
    List<Product> getProductByCategoryIdByNativeQuery(@Param("categoryId") Long categoryId);

    //Search products by keyword in title or description
    @Query("SELECT p FROM Product p WHERE LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Product> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    //Get products by category with pagination
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    //Implement Product Projection
    @Query("SELECT p.title AS title, p.id AS id FROM Product AS p WHERE p.category.id =:categoryId")
    List<ProductProjection> getProductByCategoryIdUsingProjections(@Param("categoryId") Long categoryId);
}
