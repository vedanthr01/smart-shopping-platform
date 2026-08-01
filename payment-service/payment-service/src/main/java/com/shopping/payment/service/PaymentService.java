package com.shopping.payment.service;

import com.shopping.payment.dto.*;
import com.shopping.payment.model.Payment;
import com.shopping.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    // ✅ PROCESS PAYMENT
    // @Transactional ensures if anything fails,
    // the entire operation is rolled back!
    @Transactional
    public ApiResponse<PaymentResponse> processPayment(
            PaymentRequest request,
            String username) {

        // Check if payment already exists for this order
        if (paymentRepository.existsByOrderId(
                request.getOrderId())) {
            return ApiResponse.error(
                    "Payment already processed for order: "
                            + request.getOrderId());
        }

        // Simulate payment processing
        // In real world: integrate with Razorpay/Stripe API
        boolean paymentSuccessful = simulatePayment(
                request.getPaymentMethod());

        Payment payment = Payment.builder()
                .orderId(request.getOrderId())
                .username(username)
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .status(paymentSuccessful
                        ? Payment.PaymentStatus.SUCCESS
                        : Payment.PaymentStatus.FAILED)
                .failureReason(paymentSuccessful
                        ? null
                        : "Payment gateway declined")
                .build();

        Payment saved = paymentRepository.save(payment);

        String message = paymentSuccessful
                ? "Payment successful!"
                : "Payment failed!";

        return ApiResponse.success(message,
                PaymentResponse.fromEntity(saved));
    }

    // ✅ GET PAYMENT BY ORDER ID
    public ApiResponse<PaymentResponse> getByOrderId(
            Long orderId) {
        Payment payment = paymentRepository
                .findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException(
                        "Payment not found for order: " + orderId));
        return ApiResponse.success("Payment fetched",
                PaymentResponse.fromEntity(payment));
    }

    // ✅ GET MY PAYMENTS
    public ApiResponse<List<PaymentResponse>> getMyPayments(
            String username) {
        List<PaymentResponse> payments = paymentRepository
                .findByUsername(username).stream()
                .map(PaymentResponse::fromEntity)
                .collect(Collectors.toList());
        return ApiResponse.success("Payments fetched", payments);
    }

    // ✅ GET ALL PAYMENTS (Admin)
    public ApiResponse<List<PaymentResponse>> getAllPayments() {
        List<PaymentResponse> payments = paymentRepository
                .findAll().stream()
                .map(PaymentResponse::fromEntity)
                .collect(Collectors.toList());
        return ApiResponse.success("All payments", payments);
    }

    // ✅ REFUND PAYMENT
    @Transactional
    public ApiResponse<PaymentResponse> refund(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Payment not found: " + id));

        if (payment.getStatus() !=
                Payment.PaymentStatus.SUCCESS) {
            return ApiResponse.error(
                    "Only successful payments can be refunded");
        }

        payment.setStatus(Payment.PaymentStatus.REFUNDED);
        Payment updated = paymentRepository.save(payment);
        return ApiResponse.success("Payment refunded",
                PaymentResponse.fromEntity(updated));
    }

    // Simulates 90% success rate payment gateway
    private boolean simulatePayment(
            Payment.PaymentMethod method) {
        return Math.random() > 0.1;
    }
}