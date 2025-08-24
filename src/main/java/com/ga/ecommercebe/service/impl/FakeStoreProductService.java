package com.ga.ecommercebe.service.impl;


import com.ga.ecommercebe.dto.product.CreateProductRequestDto;
import com.ga.ecommercebe.dto.product.FakeStoreProductDto;
import com.ga.ecommercebe.dto.product.UpdateProductRequestDto;
import com.ga.ecommercebe.exception.ProductNotFoundException;
import com.ga.ecommercebe.model.Category;
import com.ga.ecommercebe.model.Product;
import com.ga.ecommercebe.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

//This annotation here is going to tell SpringBoot
//that this is one of our important class
//so create an object of this
@Slf4j
@Service("fakeStoreProductService")
public class FakeStoreProductService implements ProductService {

    //Inside this, fake store is going to be third party service

    //    @Autowired
    private final RestTemplate restTemplate;
    //    @Autowired
    private final RedisTemplate<String, Object> redisTemplate;

    public FakeStoreProductService(RestTemplate restTemplate, RedisTemplate<String, Object> redisTemplate) {
        this.restTemplate = restTemplate;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Product getSingleProduct(Long id) throws ProductNotFoundException {
        System.out.println("We are inside the single product in FakeStoreProductService");

        //First part assume it as table name
        //Second part: key of the product
        Product redisProduct = (Product) redisTemplate
                .opsForHash()
                .get("PRODUCTS", "PRODUCTS_" + id);

        if (redisProduct != null) {
            //Cache Hit
            return redisProduct;
        }

        //If the earlier 'if' condition is not true
        //Then we have cache miss, and then we shall hit the api for FakeStore

        FakeStoreProductDto fakeStoreProductDTO =
                restTemplate.getForObject("https://fakestoreapi.com/products/" + id,
                        FakeStoreProductDto.class);

//        System.out.println(fakeStoreProductDTO.toString());
        if (fakeStoreProductDTO == null) {
            throw new ProductNotFoundException("Product Not Found with id: " + id);
        }

        //Because we had cache miss, now we shall do cache eviction
        redisTemplate.opsForHash().put("PRODUCTS", "PRODUCTS_" + id, fakeStoreProductDTO.getProduct());

        return fakeStoreProductDTO.getProduct();
    }


//    @Override
//    public Product[] getAllProducts(FakeStoreProductDTO[] listOfProducts) {
//        return new Product[0];
//    }

//    public List<Product> getAllProducts() throws ProductNotFoundException {
//        System.out.println("In the getAllProducts API in FKSPS");
//        FakeStoreProductDTO[] fakeStoreListOfProducts =
//                restTemplate.getForObject("https://fakestoreapi.com/products/",
//                        FakeStoreProductDTO[].class);
//        if (fakeStoreListOfProducts == null) {
//            throw new ProductNotFoundException("No Products Found in the Database");
//        }
//        return new FakeStoreProductDTO().getListOfProducts(fakeStoreListOfProducts);
//    }

    @Override
    public Page<Product> getAllProducts(int pageNumber, int pageSize, String fieldName) throws ProductNotFoundException {
        FakeStoreProductDto[] fakeStoreListOfProducts =
                restTemplate.getForObject("https://fakestoreapi.com/products/",
                        FakeStoreProductDto[].class);
        if (fakeStoreListOfProducts == null) {
            throw new ProductNotFoundException("No Products Found in the Database");
        }
        List<Product> products = new FakeStoreProductDto().getListOfProducts(fakeStoreListOfProducts);
        return new PageImpl<>(products);
    }

    @Override
    public Product createProduct(Long id, String title, String description,
                                 Double price, String category, String imageUrl) {
        FakeStoreProductDto fakeStoreProductDTO = new FakeStoreProductDto();
        fakeStoreProductDTO.setId(id);
        fakeStoreProductDTO.setTitle(title);
        fakeStoreProductDTO.setDescription(description);
        fakeStoreProductDTO.setPrice(price);
        fakeStoreProductDTO.setCategory(category);
        //Added this as Homework
        //So we had to change the FakeStoreProductService class
        //And since FakeStoreProductService implements ProductService Interface
        //We had to change that method signature as well
        fakeStoreProductDTO.setImage(imageUrl);

        FakeStoreProductDto response = restTemplate.postForObject("https://fakestoreapi.com/products",
                fakeStoreProductDTO, FakeStoreProductDto.class);

        return response.getProduct();
    }

    @Override
    public Product createProduct(Long id, String title, String description, Double price, Category category, String imageUrl) {
        // Delegate to the string-based method by converting Category to string
        String categoryTitle = category != null ? category.getTitle() : "default";
        return createProduct(id, title, description, price, categoryTitle, imageUrl);
    }

    @Override
    public Product deleteProduct(Long id) throws ProductNotFoundException {
        System.out.println("Inside the delete product in FakeStoreProductService API");
        //No return type, as the restTemplate returns void for delete function
        //So, we first store the product in a temp variable
        //To show which product we are deleting
        Product deletedProduct = getSingleProduct(id);
        deletedProduct.setDeleted(true);
        restTemplate.delete("https://fakestoreapi.com/products/" + id);
        return deletedProduct;
    }


    @Override
    public Product updateProduct(Long id, String title, String description,
                                 Double price, Category category, String imageUrl) throws ProductNotFoundException {
        System.out.println("Inside the update product in FakeStoreProductService API");
        Product existingProduct = getSingleProduct(id);

        ResponseEntity<Product> responseEntity = null;
        try {
            System.out.println("Updating the Product");
            if (title != null) {
                existingProduct.setTitle(title);
            }
            if (description != null) {
                existingProduct.setDescription(description);
            }
            if (price != null) {
                existingProduct.setPrice(price);
            }
            if (category != null) {
                existingProduct.setCategory(category);
            }
            if (imageUrl != null) {
                existingProduct.setImageUrl(imageUrl);
            }

            // Create HttpEntity with the updated product
            HttpEntity<Product> requestEntity = new HttpEntity<>(existingProduct);

            // Use exchange() method instead of patchForObject
            responseEntity = restTemplate.exchange(
                    "https://fakestoreapi.com/products/" + id,
                    HttpMethod.PUT,
                    requestEntity,
                    Product.class
            );
        } catch (RuntimeException re) {
            throw new RuntimeException("Product Not Found" + re);
        }

        return responseEntity.getBody(); //responseEntity != null ? responseEntity.getBody() : null;
    }

    @Override
    public Page<Product> searchProducts(String keyword, int pageNumber, int pageSize) {
        // For fake store, just return all products filtered by keyword
        // In a real implementation, this would call the external API with search parameters
        log.info("Searching products with keyword: {} (FakeStore implementation)", keyword);

        try {
            Page<Product> allProducts = getAllProducts(pageNumber, pageSize, "title");
            // Simple client-side filtering for demo purposes
            return allProducts; // In real implementation, filter by keyword
        } catch (ProductNotFoundException e) {
            throw new RuntimeException("Error searching products", e);
        }
    }

    @Override
    public Page<Product> getProductsByCategory(Long categoryId, int pageNumber, int pageSize) {
        // For fake store, return all products
        // In a real implementation, this would call the external API with category filter
        log.info("Getting products by category: {} (FakeStore implementation)", categoryId);

        try {
            return getAllProducts(pageNumber, pageSize, "title");
        } catch (ProductNotFoundException e) {
            throw new RuntimeException("Error getting products by category", e);
        }
    }

    @Override
    public Product createProduct(CreateProductRequestDto request) {
        return createProduct(null, request.getTitle(), request.getDescription(), 
                            request.getPrice(), request.getCategoryTitle(), request.getImageUrl());
    }

    @Override
    public Product updateProduct(Long id, UpdateProductRequestDto request) throws ProductNotFoundException {
        // For fake store, we'll assume category is created/exists
        Category category = new Category();
        category.setId(request.getCategoryId());
        return updateProduct(id, request.getTitle(), request.getDescription(), 
                            request.getPrice(), category, request.getImageUrl());
    }

}
