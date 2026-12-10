package com.academic.sports.shopsphere.repository;

import com.academic.sports.shopsphere.domain.Order;
import com.academic.sports.shopsphere.domain.OrderStatus;
import com.academic.sports.shopsphere.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByOrderDateDesc(User user);
    List<Order> findAllByOrderByOrderDateDesc();
    long countByStatus(OrderStatus status);
}
