package com.shopping.payment.repository;

import com.shopping.payment.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // Find payment by order ID
    Optional<Payment> findByOrderId(Long orderId);

    // Find all payments by username
    List<Payment> findByUsername(String username);

    // Find all payments by status
    List<Payment> findByStatus(Payment.PaymentStatus status);

    // Check if payment already exists for an order
    boolean existsByOrderId(Long orderId);
}