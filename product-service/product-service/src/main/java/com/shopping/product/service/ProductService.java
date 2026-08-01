package com.shopping.product.service;

import com.shopping.product.dto.*;
import com.shopping.product.model.Product;
import com.shopping.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    // ✅ CREATE — Admin only
    @CacheEvict(value = "products", allEntries = true)
    public ApiResponse<ProductDTO> createProduct(ProductDTO dto) {
        if (productRepository.existsByNameAndCategory(
                dto.getName(), dto.getCategory())) {
            return ApiResponse.error(
                    "Product already exists in this category");
        }
        Product saved = productRepository.save(dto.toEntity());
        return ApiResponse.success("Product created successfully",
                ProductDTO.fromEntity(saved));
    }

    // ✅ GET ALL with Pagination — cached!
    @Cacheable(value = "products",
            key = "#page + '-' + #size + '-' + #sortBy")
    public ApiResponse<Page<ProductDTO>> getAllProducts(
            int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ProductDTO> result = productRepository.findAll(pageable)
                .map(ProductDTO::fromEntity);
        return ApiResponse.success("Products fetched", result);
    }

    // ✅ GET BY ID — cached per product
    @Cacheable(value = "product", key = "#id")
    public ApiResponse<ProductDTO> getProductById(Long id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Product not found: " + id));
        return ApiResponse.success("Product fetched",
                ProductDTO.fromEntity(p));
    }

    // ✅ UPDATE — clears cache
    @CacheEvict(value = {"products", "product"}, allEntries = true)
    public ApiResponse<ProductDTO> updateProduct(Long id, ProductDTO dto) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Product not found: " + id));
        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        existing.setPrice(dto.getPrice());
        existing.setStockQuantity(dto.getStockQuantity());
        existing.setCategory(dto.getCategory());
        existing.setBrand(dto.getBrand());
        existing.setImageUrl(dto.getImageUrl());
        existing.setStatus(dto.getStatus());
        Product updated = productRepository.save(existing);
        return ApiResponse.success("Product updated",
                ProductDTO.fromEntity(updated));
    }

    // ✅ DELETE
    @CacheEvict(value = {"products", "product"}, allEntries = true)
    public ApiResponse<Void> deleteProduct(Long id) {
        if (!productRepository.existsById(id))
            return ApiResponse.error("Product not found: " + id);
        productRepository.deleteById(id);
        return ApiResponse.success("Product deleted", null);
    }

    // ✅ SEARCH
    public ApiResponse<List<ProductDTO>> searchProducts(String keyword) {
        List<ProductDTO> results = productRepository
                .searchProducts(keyword).stream()
                .map(ProductDTO::fromEntity).collect(Collectors.toList());
        return ApiResponse.success("Search results", results);
    }

    // ✅ FILTER BY CATEGORY — cached
    @Cacheable(value = "products", key = "'category-' + #category")
    public ApiResponse<List<ProductDTO>> getByCategory(String category) {
        List<ProductDTO> results = productRepository
                .findByCategory(category).stream()
                .map(ProductDTO::fromEntity).collect(Collectors.toList());
        return ApiResponse.success("Products in " + category, results);
    }

    // ✅ FILTER BY PRICE RANGE
    public ApiResponse<List<ProductDTO>> getByPriceRange(
            Double min, Double max) {
        List<ProductDTO> results = productRepository
                .findByPriceBetween(min, max).stream()
                .map(ProductDTO::fromEntity).collect(Collectors.toList());
        return ApiResponse.success("Products in price range", results);
    }

    // ✅ GET ALL CATEGORIES
    @Cacheable(value = "categories")
    public ApiResponse<List<String>> getAllCategories() {
        return ApiResponse.success("Categories fetched",
                productRepository.findAllCategories());
    }

    // ✅ DASHBOARD STATS
    public ApiResponse<Object> getStats() {
        long total = productRepository.count();
        long active = productRepository
                .findByStatus(Product.ProductStatus.ACTIVE).size();
        long outOfStock = productRepository
                .findByStatus(Product.ProductStatus.OUT_OF_STOCK).size();
        List<String> categories = productRepository.findAllCategories();

        var stats = new Object() {
            public final long totalProducts = total;
            public final long activeProducts = active;
            public final long outOfStockProducts = outOfStock;
            public final long totalCategories = categories.size();
            public final List<String> categoryList = categories;
        };
        return ApiResponse.success("Stats fetched", stats);
    }
}