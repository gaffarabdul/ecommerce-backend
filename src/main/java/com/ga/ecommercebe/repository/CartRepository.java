package com.ga.ecommercebe.repository;

import com.ga.ecommercebe.model.Cart;
import com.ga.ecommercebe.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUserAndStatus(User user, Cart.CartStatus status);
    Optional<Cart> findByUserId(Long userId);
}
