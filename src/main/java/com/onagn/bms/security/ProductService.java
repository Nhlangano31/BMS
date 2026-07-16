package com.onagn.bms.service;

import com.onagn.bms.entity.Product;
import com.onagn.bms.entity.Supplier;
import com.onagn.bms.repository.ProductRepository;
import com.onagn.bms.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAllActive();
    }

    public Product getProductById(UUID id) {
        return productRepository.findActiveById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    public Product getProductBySku(String sku) {
        return productRepository.findActiveBySku(sku)
                .orElseThrow(() -> new RuntimeException("Product not found with sku: " + sku));
    }

    public List<Product> searchProductsByName(String name) {
        return productRepository.findActiveByNameContaining(name);
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findActiveByCategory(category);
    }

    public List<Product> getLowStockProducts() {
        return productRepository.findLowStockProducts();
    }

    public List<Product> getProductsBySupplier(UUID supplierId) {
        return productRepository.findActiveBySupplierId(supplierId);
    }

    @Transactional
    public Product createProduct(Product product, UUID supplierId) {
        // Check if SKU already exists
        if (productRepository.existsBySkuAndDeletedAtIsNull(product.getSku())) {
            throw new RuntimeException("Product with SKU " + product.getSku() + " already exists");
        }

        // Validate stock levels
        if (product.getMinStockLevel() > product.getMaxStockLevel()) {
            throw new RuntimeException("Min stock level cannot be greater than max stock level");
        }

        // Set supplier if provided
        if (supplierId != null) {
            Supplier supplier = supplierRepository.findActiveById(supplierId)
                    .orElseThrow(() -> new RuntimeException("Supplier not found with id: " + supplierId));
            product.setSupplier(supplier);
        }

        return productRepository.save(product);
    }

    @Transactional
    public Product updateProduct(UUID id, Product updatedProduct, UUID supplierId) {
        Product existingProduct = getProductById(id);

        // Check if SKU is being changed and if it's already taken
        if (!existingProduct.getSku().equals(updatedProduct.getSku())) {
            if (productRepository.existsBySkuAndDeletedAtIsNull(updatedProduct.getSku())) {
                throw new RuntimeException("Product with SKU " + updatedProduct.getSku() + " already exists");
            }
        }

        // Validate stock levels
        if (updatedProduct.getMinStockLevel() > updatedProduct.getMaxStockLevel()) {
            throw new RuntimeException("Min stock level cannot be greater than max stock level");
        }

        // Update fields
        existingProduct.setName(updatedProduct.getName());
        existingProduct.setSku(updatedProduct.getSku());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setPurchasePrice(updatedProduct.getPurchasePrice());
        existingProduct.setSellingPrice(updatedProduct.getSellingPrice());
        existingProduct.setCurrentStock(updatedProduct.getCurrentStock());
        existingProduct.setMinStockLevel(updatedProduct.getMinStockLevel());
        existingProduct.setMaxStockLevel(updatedProduct.getMaxStockLevel());
        existingProduct.setCategory(updatedProduct.getCategory());

        // Update supplier if provided
        if (supplierId != null) {
            Supplier supplier = supplierRepository.findActiveById(supplierId)
                    .orElseThrow(() -> new RuntimeException("Supplier not found with id: " + supplierId));
            existingProduct.setSupplier(supplier);
        } else {
            existingProduct.setSupplier(null);
        }

        return productRepository.save(existingProduct);
    }

    @Transactional
    public void deleteProduct(UUID id) {
        Product product = getProductById(id);
        product.setDeletedAt(LocalDateTime.now());
        productRepository.save(product);
    }

    @Transactional
    public Product adjustStock(UUID id, Integer quantityChange) {
        Product product = getProductById(id);

        int newStock = product.getCurrentStock() + quantityChange;
        if (newStock < 0) {
            throw new RuntimeException("Insufficient stock. Current stock: " + product.getCurrentStock() +
                    ", attempted change: " + quantityChange);
        }

        product.setCurrentStock(newStock);
        return productRepository.save(product);
    }
}