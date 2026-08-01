package com.shopping.payment.controller;

import com.shopping.payment.dto.*;
import com.shopping.payment.service.PaymentService;
import com.shopping.payment.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final JwtUtil jwtUtil;

    // ✅ PROCESS PAYMENT
    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>>
    processPayment(
            @Valid @RequestBody PaymentRequest request,
            HttpServletRequest httpRequest) {
        String token = extractToken(httpRequest);
        String username = jwtUtil.extractUsername(token);
        return ResponseEntity.ok(
                paymentService.processPayment(request, username));
    }

    // ✅ GET PAYMENT BY ORDER ID
    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<PaymentResponse>>
    getByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.ok(
                paymentService.getByOrderId(orderId));
    }

    // ✅ GET MY PAYMENTS
    @GetMapping("/my-payments")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>>
    getMyPayments(HttpServletRequest httpRequest) {
        String token = extractToken(httpRequest);
        String username = jwtUtil.extractUsername(token);
        return ResponseEntity.ok(
                paymentService.getMyPayments(username));
    }

    // ✅ GET ALL PAYMENTS — Admin only
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>>
    getAllPayments() {
        return ResponseEntity.ok(
                paymentService.getAllPayments());
    }

    // ✅ REFUND — Admin only
    @PutMapping("/{id}/refund")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<PaymentResponse>>
    refund(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.refund(id));
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        return header != null ? header.substring(7) : "";
    }
}