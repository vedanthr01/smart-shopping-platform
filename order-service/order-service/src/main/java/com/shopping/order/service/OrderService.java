package com.shopping.order.service;

import com.shopping.order.dto.*;
import com.shopping.order.feign.ProductClient;
import com.shopping.order.model.*;
import com.shopping.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    // ✅ PLACE ORDER
    @Transactional
    public ApiResponse<OrderResponse> placeOrder(
            OrderRequest request, String username, Long userId) {

        List<OrderItem> orderItems = new ArrayList<>();
        double totalAmount = 0.0;

        // Validate each product via Feign call to Product Service
        for (OrderItemRequest itemReq : request.getItems()) {
            try {
                Map<String, Object> response =
                        productClient.getProductById(itemReq.getProductId());

                // Extract product data from response
                @SuppressWarnings("unchecked")
                Map<String, Object> product =
                        (Map<String, Object>) response.get("data");

                if (product == null) {
                    return ApiResponse.error(
                            "Product not found: " + itemReq.getProductId());
                }

                String productName = (String) product.get("name");
                Double price = ((Number) product.get("price")).doubleValue();
                Integer stock = ((Number) product.get("stockQuantity")).intValue();

                // Check stock availability
                if (stock < itemReq.getQuantity()) {
                    return ApiResponse.error(
                            "Insufficient stock for: " + productName
                                    + " (Available: " + stock + ")");
                }

                double subtotal = price * itemReq.getQuantity();
                totalAmount += subtotal;

                OrderItem item = OrderItem.builder()
                        .productId(itemReq.getProductId())
                        .productName(productName)
                        .quantity(itemReq.getQuantity())
                        .price(price)
                        .subtotal(subtotal)
                        .build();

                orderItems.add(item);

            } catch (Exception e) {
                return ApiResponse.error(
                        "Error fetching product: " + itemReq.getProductId()
                                + " - " + e.getMessage());
            }
        }

        // Create and save order
        Order order = Order.builder()
                .userId(userId)
                .username(username)
                .totalAmount(totalAmount)
                .shippingAddress(request.getShippingAddress())
                .status(Order.OrderStatus.PENDING)
                .build();

        // Link items to order
        for (OrderItem item : orderItems) {
            item.setOrder(order);
        }
        order.setItems(orderItems);

        Order saved = orderRepository.save(order);
        return ApiResponse.success("Order placed successfully",
                OrderResponse.fromEntity(saved));
    }

    // ✅ GET ORDER BY ID
    public ApiResponse<OrderResponse> getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Order not found: " + id));
        return ApiResponse.success("Order fetched",
                OrderResponse.fromEntity(order));
    }

    // ✅ GET MY ORDERS
    public ApiResponse<List<OrderResponse>> getMyOrders(String username) {
        List<OrderResponse> orders = orderRepository
                .findByUsername(username).stream()
                .map(OrderResponse::fromEntity)
                .collect(Collectors.toList());
        return ApiResponse.success("Orders fetched", orders);
    }

    // ✅ GET ALL ORDERS (Admin)
    public ApiResponse<List<OrderResponse>> getAllOrders() {
        List<OrderResponse> orders = orderRepository.findAll()
                .stream().map(OrderResponse::fromEntity)
                .collect(Collectors.toList());
        return ApiResponse.success("All orders fetched", orders);
    }

    // ✅ UPDATE ORDER STATUS (Admin)
    @Transactional
    public ApiResponse<OrderResponse> updateStatus(
            Long id, String status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Order not found: " + id));
        order.setStatus(Order.OrderStatus.valueOf(status));
        Order updated = orderRepository.save(order);
        return ApiResponse.success("Order status updated",
                OrderResponse.fromEntity(updated));
    }

    // ✅ CANCEL ORDER
    @Transactional
    public ApiResponse<OrderResponse> cancelOrder(
            Long id, String username) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Order not found: " + id));

        if (!order.getUsername().equals(username)) {
            return ApiResponse.error(
                    "You can only cancel your own orders");
        }
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            return ApiResponse.error(
                    "Only PENDING orders can be cancelled");
        }
        order.setStatus(Order.OrderStatus.CANCELLED);
        Order updated = orderRepository.save(order);
        return ApiResponse.success("Order cancelled",
                OrderResponse.fromEntity(updated));
    }
}