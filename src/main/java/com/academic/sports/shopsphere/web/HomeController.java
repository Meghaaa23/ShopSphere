package com.academic.sports.shopsphere.web;

import com.academic.sports.shopsphere.domain.Product;
import com.academic.sports.shopsphere.service.ProductService;
import com.academic.sports.shopsphere.service.ReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final ProductService productService;
    private final ReviewService reviewService;

    public HomeController(ProductService productService, ReviewService reviewService) {
        this.productService = productService;
        this.reviewService = reviewService;
    }

    @GetMapping({"/", "/products"})
    public String catalog(@RequestParam(value = "q", required = false) String q, Model model) {
        model.addAttribute("products", productService.search(q));
        model.addAttribute("q", q == null ? "" : q);
        return "index";
    }

    @GetMapping("/products/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Product product = productService.get(id);
        model.addAttribute("product", product);
        model.addAttribute("reviews", reviewService.forProduct(product));
        return "product-detail";
    }
}
