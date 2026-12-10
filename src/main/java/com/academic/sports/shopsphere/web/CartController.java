package com.academic.sports.shopsphere.web;

import com.academic.sports.shopsphere.domain.User;
import com.academic.sports.shopsphere.service.CartService;
import com.academic.sports.shopsphere.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final UserService userService;

    public CartController(CartService cartService, UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
    }

    private User current(Principal principal) {
        return userService.getByEmail(principal.getName());
    }

    @GetMapping
    public String cart(Principal principal, Model model) {
        User user = current(principal);
        model.addAttribute("items", cartService.items(user));
        model.addAttribute("total", cartService.total(user));
        return "cart";
    }

    @PostMapping("/add")
    public String add(@RequestParam Long productId,
                      @RequestParam(defaultValue = "1") int quantity,
                      Principal principal) {
        cartService.add(current(principal), productId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String update(@RequestParam Long cartItemId,
                         @RequestParam int quantity,
                         Principal principal) {
        cartService.updateQuantity(current(principal), cartItemId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String remove(@RequestParam Long cartItemId, Principal principal) {
        cartService.remove(current(principal), cartItemId);
        return "redirect:/cart";
    }
}
