package com.academic.sports.shopsphere.web;

import com.academic.sports.shopsphere.domain.Product;
import com.academic.sports.shopsphere.domain.User;
import com.academic.sports.shopsphere.service.ProductService;
import com.academic.sports.shopsphere.service.ReviewService;
import com.academic.sports.shopsphere.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final ProductService productService;
    private final UserService userService;

    public ReviewController(ReviewService reviewService, ProductService productService, UserService userService) {
        this.reviewService = reviewService;
        this.productService = productService;
        this.userService = userService;
    }

    @PostMapping
    public String add(@RequestParam Long productId,
                      @RequestParam int rating,
                      @RequestParam(required = false) String comment,
                      Principal principal,
                      RedirectAttributes ra) {
        User user = userService.getByEmail(principal.getName());
        Product product = productService.get(productId);
        try {
            reviewService.add(user, product, rating, comment);
            ra.addFlashAttribute("message", "Thanks for your review!");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/products/" + productId;
    }
}
