package com.shopping.product.dto;

import com.shopping.product.model.Product;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDTO {

    private Long id;

    @NotBlank(message = "Product name is required")
    private String name;

    private String description;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private Double price;

    @NotNull(message = "Stock is required")
    @Min(value = 0)
    private Integer stockQuantity;

    @NotBlank(message = "Category is required")
    private String category;

    private String brand;
    private String imageUrl;
    private Product.ProductStatus status;

    public static ProductDTO fromEntity(Product p) {
        return ProductDTO.builder()
                .id(p.getId())
                .name(p.getName())
                .description(p.getDescription())
                .price(p.getPrice())
                .stockQuantity(p.getStockQuantity())
                .category(p.getCategory())
                .brand(p.getBrand())
                .imageUrl(p.getImageUrl())
                .status(p.getStatus())
                .build();
    }

    public Product toEntity() {
        return Product.builder()
                .id(this.id)
                .name(this.name)
                .description(this.description)
                .price(this.price)
                .stockQuantity(this.stockQuantity)
                .category(this.category)
                .brand(this.brand)
                .imageUrl(this.imageUrl)
                .status(this.status)
                .build();
    }
}