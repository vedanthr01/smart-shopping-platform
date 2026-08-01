package com.shopping.order.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@FeignClient(name = "product-service")
// ↑ "product-service" must match spring.application.name
// in product-service's application.properties
// Feign uses Eureka to find the actual URL automatically!
public interface ProductClient {

    @GetMapping("/api/products/{id}")
    Map<String, Object> getProductById(@PathVariable("id") Long id);

    @PutMapping("/api/products/{id}")
    Map<String, Object> updateProduct(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> product);
}