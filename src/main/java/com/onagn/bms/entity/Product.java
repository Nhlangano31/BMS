package com.onagn.bms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "products")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
    @Column(nullable = false, length = 100)
    private String name;

    @NotBlank(message = "SKU is required")
    @Size(min = 2, max = 50, message = "SKU must be between 2 and 50 characters")
    @Column(unique = true, nullable = false, length = 50)
    private String sku;

    @Column(length = 500)
    private String description;

    @NotNull(message = "Purchase price is required")
    @Min(value = 0, message = "Purchase price must be positive")
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal purchasePrice;

    @NotNull(message = "Selling price is required")
    @Min(value = 0, message = "Selling price must be positive")
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal sellingPrice;

    @NotNull(message = "Current stock is required")
    @Min(value = 0, message = "Current stock cannot be negative")
    @Column(nullable = false)
    private Integer currentStock;

    @NotNull(message = "Min stock level is required")
    @Min(value = 0, message = "Min stock level cannot be negative")
    @Column(nullable = false)
    private Integer minStockLevel;

    @NotNull(message = "Max stock level is required")
    @Min(value = 0, message = "Max stock level cannot be negative")
    @Column(nullable = false)
    private Integer maxStockLevel;

    @Column(length = 50)
    private String category;

    @ManyToOne
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Column
    private LocalDateTime deletedAt;

    @Version
    @Column(nullable = false)
    @Builder.Default
    private Long version = 0L;
}