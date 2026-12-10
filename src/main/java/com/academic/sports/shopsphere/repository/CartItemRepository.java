package com.academic.sports.shopsphere.repository;

import com.academic.sports.shopsphere.domain.CartItem;
import com.academic.sports.shopsphere.domain.Product;
import com.academic.sports.shopsphere.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(User user);
    Optional<CartItem> findByUserAndProduct(User user, Product product);
    void deleteByUser(User user);
}
