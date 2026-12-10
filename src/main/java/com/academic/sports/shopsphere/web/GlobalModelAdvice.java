package com.academic.sports.shopsphere.web;

import com.academic.sports.shopsphere.service.CartService;
import com.academic.sports.shopsphere.service.UserService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Adds the cart-item count to every page so the navbar badge works everywhere. */
@ControllerAdvice
public class GlobalModelAdvice {

    private final CartService cartService;
    private final UserService userService;

    public GlobalModelAdvice(CartService cartService, UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
    }

    @ModelAttribute("cartCount")
    public int cartCount(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return 0;
        }
        boolean customer = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"));
        if (!customer) {
            return 0;
        }
        try {
            return cartService.count(userService.getByEmail(auth.getName()));
        } catch (RuntimeException e) {
            return 0;
        }
    }
}
