package com.academic.sports.shopsphere.service;

import com.academic.sports.shopsphere.domain.CartItem;
import com.academic.sports.shopsphere.domain.Product;
import com.academic.sports.shopsphere.domain.User;
import com.academic.sports.shopsphere.repository.CartItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductService productService;

    public CartService(CartItemRepository cartItemRepository, ProductService productService) {
        this.cartItemRepository = cartItemRepository;
        this.productService = productService;
    }

    public List<CartItem> items(User user) {
        return cartItemRepository.findByUser(user);
    }

    public BigDecimal total(User user) {
        return items(user).stream()
                .map(ci -> ci.getProduct().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int count(User user) {
        return items(user).stream().mapToInt(CartItem::getQuantity).sum();
    }

    @Transactional
    public void add(User user, Long productId, int quantity) {
        Product product = productService.get(productId);
        int qty = Math.max(1, quantity);
        CartItem item = cartItemRepository.findByUserAndProduct(user, product).orElse(null);
        if (item == null) {
            item = new CartItem();
            item.setUser(user);
            item.setProduct(product);
            item.setQuantity(qty);
        } else {
            item.setQuantity(item.getQuantity() + qty);
        }
        cartItemRepository.save(item);
    }

    @Transactional
    public void updateQuantity(User user, Long cartItemId, int quantity) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found"));
        if (!item.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Not your cart item");
        }
        if (quantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }
    }

    @Transactional
    public void remove(User user, Long cartItemId) {
        cartItemRepository.findById(cartItemId).ifPresent(item -> {
            if (item.getUser().getId().equals(user.getId())) {
                cartItemRepository.delete(item);
            }
        });
    }

    @Transactional
    public void clear(User user) {
        cartItemRepository.deleteByUser(user);
    }
}
