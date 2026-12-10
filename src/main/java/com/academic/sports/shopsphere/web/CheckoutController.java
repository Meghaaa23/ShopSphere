package com.academic.sports.shopsphere.web;

import com.academic.sports.shopsphere.domain.Order;
import com.academic.sports.shopsphere.domain.PaymentMethod;
import com.academic.sports.shopsphere.domain.User;
import com.academic.sports.shopsphere.service.CartService;
import com.academic.sports.shopsphere.service.OrderService;
import com.academic.sports.shopsphere.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final CartService cartService;
    private final OrderService orderService;
    private final UserService userService;

    public CheckoutController(CartService cartService, OrderService orderService, UserService userService) {
        this.cartService = cartService;
        this.orderService = orderService;
        this.userService = userService;
    }

    private User current(Principal principal) {
        return userService.getByEmail(principal.getName());
    }

    @GetMapping
    public String show(Principal principal, Model model, RedirectAttributes ra) {
        User user = current(principal);
        if (cartService.items(user).isEmpty()) {
            ra.addFlashAttribute("error", "Your cart is empty.");
            return "redirect:/cart";
        }
        model.addAttribute("items", cartService.items(user));
        model.addAttribute("total", cartService.total(user));
        model.addAttribute("paymentMethods", PaymentMethod.values());
        return "checkout";
    }

    @PostMapping
    public String place(@RequestParam String line1,
                        @RequestParam String city,
                        @RequestParam String postalCode,
                        @RequestParam(required = false) String phone,
                        @RequestParam PaymentMethod paymentMethod,
                        Principal principal,
                        RedirectAttributes ra) {
        try {
            Order order = orderService.checkout(current(principal), paymentMethod, line1, city, postalCode, phone);
            ra.addFlashAttribute("message", "Order #" + order.getId() + " placed successfully.");
            return "redirect:/orders/" + order.getId();
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/cart";
        }
    }
}
