package com.shopping.order.controller;

import com.shopping.order.dto.*;
import com.shopping.order.service.OrderService;
import com.shopping.order.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final JwtUtil jwtUtil;

    // ✅ PLACE ORDER
    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @Valid @RequestBody OrderRequest request,
            HttpServletRequest httpRequest) {
        String token = extractToken(httpRequest);
        String username = jwtUtil.extractUsername(token);
        Long userId = jwtUtil.extractUserId(token);
        if (userId == null) userId = 0L;
        return ResponseEntity.ok(
                orderService.placeOrder(request, username, userId));
    }

    // ✅ GET MY ORDERS
    @GetMapping("/my-orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> myOrders(
            HttpServletRequest httpRequest) {
        String token = extractToken(httpRequest);
        String username = jwtUtil.extractUsername(token);
        return ResponseEntity.ok(orderService.getMyOrders(username));
    }

    // ✅ GET ORDER BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getById(
            @PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    // ✅ GET ALL ORDERS — Admin only
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    // ✅ UPDATE STATUS — Admin only
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(orderService.updateStatus(id, status));
    }

    // ✅ CANCEL ORDER
    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancel(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        String token = extractToken(httpRequest);
        String username = jwtUtil.extractUsername(token);
        return ResponseEntity.ok(orderService.cancelOrder(id, username));
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        return header != null ? header.substring(7) : "";
    }
}