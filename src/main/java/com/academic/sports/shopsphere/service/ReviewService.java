package com.academic.sports.shopsphere.service;

import com.academic.sports.shopsphere.domain.Product;
import com.academic.sports.shopsphere.domain.Review;
import com.academic.sports.shopsphere.domain.User;
import com.academic.sports.shopsphere.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public List<Review> forProduct(Product product) {
        return reviewRepository.findByProductOrderByCreatedAtDesc(product);
    }

    public void add(User user, Product product, int rating, String comment) {
        if (reviewRepository.existsByUserAndProduct(user, product)) {
            throw new IllegalArgumentException("You have already reviewed this product.");
        }
        int r = Math.max(1, Math.min(5, rating));
        Review review = new Review();
        review.setUser(user);
        review.setProduct(product);
        review.setRating(r);
        review.setComment(comment);
        reviewRepository.save(review);
    }
}
