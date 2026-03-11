package com.access.productInventoryTracker.service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.access.productInventoryTracker.dto.ProductDTO;
import com.access.productInventoryTracker.model.Product;
import com.access.productInventoryTracker.repository.ProductRepository;

// Using @ExtendWith instead of @SpringBootTest — we only need Mockito for unit tests,
// no need to boot the full Spring context, making tests significantly faster.
@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    // Runs before each test to ensure a fresh, consistent mock dataset.
    @BeforeEach
    public void setupMockProducts() {
        List<Product> mockProducts = Arrays.asList(
            new Product(1L, "Laptop", 1500.0, "Electronics", true),
            new Product(2L, "Smartphone", 800.0, "Electronics", false),
            new Product(3L, "Coffee Maker", 100.0, "Home Appliances", true),
            new Product(4L, "Blender", 150.0, "Home Appliances", true),
            new Product(5L, "T-Shirt", 30.0, "Apparel", true),
            new Product(6L, "Jeans", 45.0, "Apparel", true),
            new Product(7L, "Desk Lamp", 89.99, "Home Appliances", false),
            new Product(8L, "Wall Art", 120.0, "Home Decor", true),
            new Product(9L, "Sneakers", 75.0, "Apparel", true),
            new Product(10L, "Wristwatch", 250.0, "Accessories", false),
            new Product(11L, "Backpack", 60.0, "Accessories", true),
            new Product(12L, "Microwave Oven", 99.0, "Home Appliances", false),
            new Product(13L, "Floor Rug", 150.0, "Home Decor", true),
            new Product(14L, "Speaker", 300.0, "Electronics", true),
            new Product(15L, "E-reader", 200.0, "Electronics", false),
            new Product(16L, "Gaming Console", 499.99, "Electronics", true),
            new Product(17L, "Office Chair", 220.0, "Office Supplies", true),
            new Product(18L, "Pen Set", 29.99, "Office Supplies", true),
            new Product(19L, "Mountain Bike", 489.0, "Outdoor", true),
            new Product(20L, "Camping Tent", 270.0, "Outdoor", false)
        );

        // lenient() is required because some tests (e.g. null/negative input validation)
        // throw before findAll() is ever called, which Mockito strict mode flags as
        // "unnecessary stubbing". Lenient allows shared setup without false failures.
        lenient().when(productRepository.findAll()).thenReturn(mockProducts);
    }

    @Nested
    @DisplayName("getAllProducts Tests")
    class GetAllProductsTests {

        @Test
        @DisplayName("should return all 20 products")
        void shouldReturnAllProducts() {
            List<ProductDTO> result = productService.getAllProducts();

            assertNotNull(result);
            assertEquals(20, result.size());
        }

        @Test
        @DisplayName("should preserve original category casing in DTOs")
        void shouldPreserveCategoryCasing() {
            List<ProductDTO> result = productService.getAllProducts();

            ProductDTO laptop = result.stream()
                .filter(p -> p.name().equals("Laptop"))
                .findFirst()
                .orElseThrow();

            assertEquals("Electronics", laptop.category());
        }

        @Test
        @DisplayName("should correctly map all entity fields to DTO")
        void shouldCorrectlyMapFieldsToDTO() {
            List<ProductDTO> result = productService.getAllProducts();

            ProductDTO laptop = result.stream()
                .filter(p -> p.id().equals(1L))
                .findFirst()
                .orElseThrow();

            assertEquals(1L, laptop.id());
            assertEquals("Laptop", laptop.name());
            assertEquals(1500.0, laptop.price());
            assertEquals("Electronics", laptop.category());
            assertTrue(laptop.available());
        }

        @Test
        @DisplayName("should return empty list when repository has no products")
        void shouldReturnEmptyListWhenNoProducts() {
            when(productRepository.findAll()).thenReturn(Collections.emptyList());

            List<ProductDTO> result = productService.getAllProducts();

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("getProductsByCategory Tests")
    class GetProductsByCategoryTests {

        @Test
        @DisplayName("should return only Electronics products")
        void shouldReturnElectronicsProducts() {
            List<ProductDTO> result = productService.getProductsByCategory("Electronics");

            assertEquals(5, result.size());
            assertTrue(result.stream().allMatch(p -> p.category().equalsIgnoreCase("Electronics")));
        }

        @Test
        @DisplayName("should return only Apparel products")
        void shouldReturnApparelProducts() {
            List<ProductDTO> result = productService.getProductsByCategory("Apparel");

            assertEquals(3, result.size());
            assertTrue(result.stream().allMatch(p -> p.category().equalsIgnoreCase("Apparel")));
        }

        @Test
        @DisplayName("should be case-insensitive when filtering by category")
        void shouldBeCaseInsensitive() {
            List<ProductDTO> lowercase = productService.getProductsByCategory("electronics");
            List<ProductDTO> uppercase = productService.getProductsByCategory("ELECTRONICS");
            List<ProductDTO> mixedCase = productService.getProductsByCategory("ElEcTrOnIcS");

            assertEquals(5, lowercase.size());
            assertEquals(5, uppercase.size());
            assertEquals(5, mixedCase.size());
        }

        @Test
        @DisplayName("should return empty list for non-existent category")
        void shouldReturnEmptyListForNonExistentCategory() {
            List<ProductDTO> result = productService.getProductsByCategory("NonExistent");

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("should preserve original category casing in returned DTOs")
        void shouldPreserveOriginalCategoryCasing() {
            List<ProductDTO> result = productService.getProductsByCategory("electronics");

            assertTrue(result.stream().allMatch(p -> p.category().equals("Electronics")));
        }

        @Test
        @DisplayName("should return both available and unavailable products for a category")
        void shouldReturnBothAvailableAndUnavailableProducts() {
            List<ProductDTO> result = productService.getProductsByCategory("Electronics");

            long availableCount = result.stream().filter(ProductDTO::available).count();
            long unavailableCount = result.stream().filter(p -> !p.available()).count();

            assertEquals(3, availableCount);
            assertEquals(2, unavailableCount);
        }

        @Test
        @DisplayName("should throw exception when category is null")
        void shouldThrowExceptionWhenCategoryIsNull() {
            IllegalArgumentException exception = org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> productService.getProductsByCategory(null)
            );

            assertEquals("Category must not be null", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("getProductsByPriceRange Tests")
    class GetProductsByPriceRangeTests {

        @Test
        @DisplayName("should return products within the specified price range")
        void shouldReturnProductsWithinPriceRange() {
            List<ProductDTO> result = productService.getProductsByPriceRange(100.0, 300.0);

            assertNotNull(result);
            assertEquals(9, result.size());
            assertTrue(result.stream().allMatch(p -> p.price() >= 100.0 && p.price() <= 300.0));
        }

        @Test
        @DisplayName("should include products at exact boundary prices")
        void shouldIncludeProductsAtExactBoundaryPrices() {
            // Pen Set = 29.99, T-Shirt = 30.0
            List<ProductDTO> result = productService.getProductsByPriceRange(30.0, 30.0);

            assertEquals(1, result.size());
            assertEquals("T-Shirt", result.get(0).name());
        }

        @Test
        @DisplayName("should return empty list when no products fall within range")
        void shouldReturnEmptyListWhenNoProductsInRange() {
            List<ProductDTO> result = productService.getProductsByPriceRange(5000.0, 10000.0);

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("should return all products when range covers entire price spectrum")
        void shouldReturnAllProductsWhenRangeCoversAll() {
            List<ProductDTO> result = productService.getProductsByPriceRange(0.0, 2000.0);

            assertEquals(20, result.size());
        }

        @Test
        @DisplayName("should handle narrow range with fractional prices")
        void shouldHandleNarrowRangeWithFractionalPrices() {
            List<ProductDTO> result = productService.getProductsByPriceRange(29.99, 89.99);

            assertTrue(result.stream().anyMatch(p -> p.name().equals("Pen Set")));
            assertTrue(result.stream().anyMatch(p -> p.name().equals("Desk Lamp")));
            assertTrue(result.stream().allMatch(p -> p.price() >= 29.99 && p.price() <= 89.99));
        }

        @Test
        @DisplayName("should throw exception when min price exceeds max price")
        void shouldThrowExceptionWhenMinExceedsMax() {
            IllegalArgumentException exception = org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> productService.getProductsByPriceRange(500.0, 100.0)
            );

            assertEquals("Minimum price must not exceed maximum price", exception.getMessage());
        }

        @Test
        @DisplayName("should throw exception when negative price is provided")
        void shouldThrowExceptionWhenNegativePrice() {
            IllegalArgumentException exception = org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> productService.getProductsByPriceRange(-10.0, 100.0)
            );

            assertEquals("Price values must not be negative", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("getProductsByAvailability Tests")
    class GetProductsByAvailabilityTests {

        @Test
        @DisplayName("should return only available products when true")
        void shouldReturnOnlyAvailableProducts() {
            List<ProductDTO> result = productService.getProductsByAvailability(true);

            assertNotNull(result);
            assertEquals(14, result.size());
            assertTrue(result.stream().allMatch(ProductDTO::available));
        }

        @Test
        @DisplayName("should return only unavailable products when false")
        void shouldReturnOnlyUnavailableProducts() {
            List<ProductDTO> result = productService.getProductsByAvailability(false);

            assertNotNull(result);
            assertEquals(6, result.size());
            assertTrue(result.stream().noneMatch(ProductDTO::available));
        }

        @Test
        @DisplayName("should return counts that sum to total products")
        void shouldReturnCountsThatSumToTotal() {
            List<ProductDTO> available = productService.getProductsByAvailability(true);
            List<ProductDTO> unavailable = productService.getProductsByAvailability(false);

            assertEquals(20, available.size() + unavailable.size());
        }

        @Test
        @DisplayName("should return products from multiple categories")
        void shouldReturnProductsFromMultipleCategories() {
            List<ProductDTO> result = productService.getProductsByAvailability(true);

            long distinctCategories = result.stream()
                .map(ProductDTO::category)
                .distinct()
                .count();

            assertTrue(distinctCategories > 1);
        }

        @Test
        @DisplayName("should return empty list when no products match availability")
        void shouldReturnEmptyListWhenNoProductsMatchAvailability() {
            when(productRepository.findAll()).thenReturn(Collections.emptyList());

            List<ProductDTO> result = productService.getProductsByAvailability(true);

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }
}