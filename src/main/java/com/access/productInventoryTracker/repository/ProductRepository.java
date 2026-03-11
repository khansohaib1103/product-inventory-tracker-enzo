package com.access.productInventoryTracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.access.productInventoryTracker.model.Product;

/**
 * Custom query methods (e.g. findProductsByCategory) were removed because:
 * 1. The original native query had broken parameter binding and only returned available products,
 *    which didn't match the service's requirement to return all products for a category.
 * 2. The assessment requires filtering via Java Stream API in the service layer,
 *    so JpaRepository's built-in findAll() is sufficient as the data source.
 * 3. Keeping unused repository methods is dead code — it adds confusion and maintenance cost.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}
