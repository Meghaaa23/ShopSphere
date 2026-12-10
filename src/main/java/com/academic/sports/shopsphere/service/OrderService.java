package com.academic.sports.shopsphere.service;

import com.academic.sports.shopsphere.domain.*;
import com.academic.sports.shopsphere.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final AddressRepository addressRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, PaymentRepository paymentRepository,
                        AddressRepository addressRepository, CartItemRepository cartItemRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.addressRepository = addressRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    /**
     * Place an order from the user's cart in ONE transaction: create the order and its line items,
     * snapshot each unit price, decrement stock, record the payment, and clear the cart.
     * If anything fails (e.g. insufficient stock) the whole thing rolls back.
     */
    @Transactional
    public Order checkout(User user, PaymentMethod method, String line1, String city, String postal, String phone) {
        List<CartItem> cart = cartItemRepository.findByUser(user);
        if (cart.isEmpty()) {
            throw new IllegalStateException("Your cart is empty.");
        }

        Address address = new Address();
        address.setUser(user);
        address.setLine1(line1);
        address.setCity(city);
        address.setPostalCode(postal);
        address.setPhone(phone);
        addressRepository.save(address);

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.NEW);
        order.setShippingAddress(address);

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : cart) {
            Product product = ci.getProduct();
            if (product.getStockQty() < ci.getQuantity()) {
                throw new IllegalStateException("Not enough stock for " + product.getName());
            }
            product.setStockQty(product.getStockQty() - ci.getQuantity());
            productRepository.save(product);

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(ci.getQuantity());
            item.setUnitPrice(product.getPrice());
            order.addItem(item);

            total = total.add(item.getLineTotal());
        }
        order.setTotalAmount(total);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(total);
        payment.setMethod(method);
        payment.setStatus(PaymentStatus.SUCCESS); // simulated gateway success
        payment.setPaidAt(LocalDateTime.now());
        order.setStatus(OrderStatus.PAID);

        orderRepository.save(order);
        paymentRepository.save(payment);

        cartItemRepository.deleteByUser(user);
        return order;
    }

    public List<Order> myOrders(User user) {
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }

    public List<Order> allOrders() {
        return orderRepository.findAllByOrderByOrderDateDesc();
    }

    public Order get(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }

    @Transactional
    public void updateStatus(Long orderId, OrderStatus status) {
        Order order = get(orderId);
        order.setStatus(status);
        orderRepository.save(order);
    }

    public long countByStatus(OrderStatus status) {
        return orderRepository.countByStatus(status);
    }

    public long totalOrders() {
        return orderRepository.count();
    }
}
