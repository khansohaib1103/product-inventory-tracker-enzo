package com.access.productInventoryTracker.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.access.productInventoryTracker.dto.ProductDTO;
import com.access.productInventoryTracker.model.Product;
import com.access.productInventoryTracker.repository.ProductRepository;

@Service
public class ProductService {
    
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    // Bug fix: removed .toLowerCase() from category mapping.
    // DTO conversion must preserve the entity's original data.
    // Transforming values here caused category filter comparisons to silently fail.
    private ProductDTO convertToDTO(Product product) {
        return new ProductDTO(
            product.getId(),
            product.getName(),
            product.getPrice(),
            product.getCategory(),
            product.isAvailable()
        );
    }
    
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    // Bug fix: replaced negated flatMap predicate with a correct filter pipeline.
    // The original !equalsIgnoreCase() returned the opposite of the intended results.
    // Uses Optional.ofNullable to gracefully handle potential null category input.
    public List<ProductDTO> getProductsByCategory(String category) {
        return Optional.ofNullable(category)
            .map(cat -> productRepository.findAll().stream()
                .filter(product -> product.getCategory().equalsIgnoreCase(cat))
                .map(this::convertToDTO)
                .collect(Collectors.toList()))
            .orElseThrow(() -> new IllegalArgumentException("Category must not be null"));
    }

    // Uses Optional to validate price parameters before filtering.
    public List<ProductDTO> getProductsByPriceRange(double minPrice, double maxPrice) {
        if (minPrice < 0 || maxPrice < 0) {
            throw new IllegalArgumentException("Price values must not be negative");
        }
        if (minPrice > maxPrice) {
            throw new IllegalArgumentException("Minimum price must not exceed maximum price");
        }

        return productRepository.findAll().stream()
            .filter(product -> product.getPrice() >= minPrice && product.getPrice() <= maxPrice)
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public List<ProductDTO> getProductsByAvailability(boolean available) {
        return productRepository.findAll().stream()
            .filter(product -> product.isAvailable() == available)
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

}
