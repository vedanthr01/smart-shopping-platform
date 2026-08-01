package com.shopping.product.controller;

import com.shopping.product.dto.*;
import com.shopping.product.model.Product;
import com.shopping.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // ✅ CREATE — Admin only
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<ProductDTO>> create(
            @Valid @RequestBody ProductDTO dto) {
        return ResponseEntity.ok(productService.createProduct(dto));
    }

    // ✅ GET ALL with pagination
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductDTO>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(
                productService.getAllProducts(page, size, sortBy, sortDir));
    }

    // ✅ GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDTO>> getById(
            @PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    // ✅ UPDATE — Admin only
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<ProductDTO>> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductDTO dto) {
        return ResponseEntity.ok(productService.updateProduct(id, dto));
    }

    // ✅ DELETE — Admin only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id) {
        return ResponseEntity.ok(productService.deleteProduct(id));
    }

    // ✅ SEARCH
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> search(
            @RequestParam String keyword) {
        return ResponseEntity.ok(productService.searchProducts(keyword));
    }

    // ✅ FILTER BY CATEGORY
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> byCategory(
            @PathVariable String category) {
        return ResponseEntity.ok(productService.getByCategory(category));
    }

    // ✅ FILTER BY PRICE RANGE
    @GetMapping("/price-range")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> byPriceRange(
            @RequestParam Double min,
            @RequestParam Double max) {
        return ResponseEntity.ok(
                productService.getByPriceRange(min, max));
    }

    // ✅ ALL CATEGORIES
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<String>>> categories() {
        return ResponseEntity.ok(productService.getAllCategories());
    }

    // ✅ STATS — Admin only
    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<Object>> stats() {
        return ResponseEntity.ok(productService.getStats());
    }
}