package com.academic.sports.shopsphere.web;

import com.academic.sports.shopsphere.domain.Order;
import com.academic.sports.shopsphere.domain.User;
import com.academic.sports.shopsphere.service.OrderService;
import com.academic.sports.shopsphere.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    private User current(Principal principal) {
        return userService.getByEmail(principal.getName());
    }

    @GetMapping
    public String myOrders(Principal principal, Model model) {
        model.addAttribute("orders", orderService.myOrders(current(principal)));
        return "orders";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Principal principal, Model model, RedirectAttributes ra) {
        User user = current(principal);
        Order order = orderService.get(id);
        if (!order.getUser().getId().equals(user.getId())) {
            ra.addFlashAttribute("error", "That order is not yours.");
            return "redirect:/orders";
        }
        model.addAttribute("order", order);
        return "order-detail";
    }
}
