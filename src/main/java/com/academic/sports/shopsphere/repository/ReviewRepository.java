package com.academic.sports.shopsphere.repository;

import com.academic.sports.shopsphere.domain.Product;
import com.academic.sports.shopsphere.domain.Review;
import com.academic.sports.shopsphere.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByProductOrderByCreatedAtDesc(Product product);
    boolean existsByUserAndProduct(User user, Product product);
}
