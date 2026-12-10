package com.academic.sports.shopsphere.repository;

import com.academic.sports.shopsphere.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
