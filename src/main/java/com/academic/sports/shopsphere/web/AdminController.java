package com.academic.sports.shopsphere.web;

import com.academic.sports.shopsphere.domain.*;
import com.academic.sports.shopsphere.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final OrderService orderService;
    private final UserService userService;

    public AdminController(ProductService productService, CategoryService categoryService,
                           OrderService orderService, UserService userService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.orderService = orderService;
        this.userService = userService;
    }

    // ---------- Dashboard ----------
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("productCount", productService.findAll().size());
        model.addAttribute("categoryCount", categoryService.findAll().size());
        model.addAttribute("userCount", userService.findAll().size());
        model.addAttribute("orderCount", orderService.totalOrders());
        model.addAttribute("newCount", orderService.countByStatus(OrderStatus.NEW));
        model.addAttribute("paidCount", orderService.countByStatus(OrderStatus.PAID));
        model.addAttribute("shippedCount", orderService.countByStatus(OrderStatus.SHIPPED));
        model.addAttribute("cancelledCount", orderService.countByStatus(OrderStatus.CANCELLED));
        return "admin/dashboard";
    }

    // ---------- Products ----------
    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("products", productService.findAll());
        return "admin/products";
    }

    @GetMapping("/products/new")
    public String newProduct(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.findAll());
        return "admin/product-form";
    }

    @GetMapping("/products/{id}/edit")
    public String editProduct(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.get(id));
        model.addAttribute("categories", categoryService.findAll());
        return "admin/product-form";
    }

    @PostMapping("/products/save")
    public String saveProduct(@RequestParam(required = false) Long id,
                              @RequestParam String name,
                              @RequestParam(required = false) String description,
                              @RequestParam BigDecimal price,
                              @RequestParam int stockQty,
                              @RequestParam(required = false) String imageUrl,
                              @RequestParam(required = false) Long categoryId,
                              RedirectAttributes ra) {
        Product product = (id != null) ? productService.get(id) : new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStockQty(stockQty);
        product.setImageUrl(imageUrl);
        product.setCategory(categoryId != null ? categoryService.get(categoryId) : null);
        productService.save(product);
        ra.addFlashAttribute("message", "Product saved.");
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes ra) {
        productService.delete(id);
        ra.addFlashAttribute("message", "Product deleted.");
        return "redirect:/admin/products";
    }

    // ---------- Categories ----------
    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin/categories";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@RequestParam String name, RedirectAttributes ra) {
        try {
            categoryService.create(name);
            ra.addFlashAttribute("message", "Category added.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes ra) {
        categoryService.delete(id);
        ra.addFlashAttribute("message", "Category deleted.");
        return "redirect:/admin/categories";
    }

    // ---------- Orders ----------
    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", orderService.allOrders());
        model.addAttribute("statuses", OrderStatus.values());
        return "admin/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam OrderStatus status, RedirectAttributes ra) {
        orderService.updateStatus(id, status);
        ra.addFlashAttribute("message", "Order #" + id + " marked " + status + ".");
        return "redirect:/admin/orders";
    }

    // ---------- Users ----------
    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("roles", Role.values());
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String setRole(@PathVariable Long id, @RequestParam Role role, RedirectAttributes ra) {
        userService.setRole(id, role);
        ra.addFlashAttribute("message", "Role updated.");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.delete(id);
        ra.addFlashAttribute("message", "User deleted.");
        return "redirect:/admin/users";
    }
}
