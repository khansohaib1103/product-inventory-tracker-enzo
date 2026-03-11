# AI Collaboration Challenge - Bulk Operations Feature

## Feature Request
Add a product update feature that allows users to perform basic update actions (price updates, category changes, deletion) with appropriate confirmation responses and error handling.

## 1. AI Tool Selection

**Which AI tool would you choose and why?**

I would choose **GitHub Copilot (Agent Mode in VS Code)** for the following reasons:

- **Deep codebase awareness:** Copilot has full workspace context — it can read existing files, understand the layered architecture (Entity → Repository → Service → DTO), and generate code that aligns with established patterns.
- **Iterative workflow:** Agent mode allows multi-turn conversation where I can review generated code, request refinements, and have it run tests — all within the IDE without context-switching.
- **Refactoring support:** It can apply edits across multiple files simultaneously (service, tests, new classes), reducing the chance of inconsistencies when a feature touches several layers.
- **Built-in test execution:** Copilot can run unit tests directly and fix failures in the same conversation loop, enabling a tight feedback cycle.

## 2. Comprehensive Prompt

**Write your complete prompt including context about the codebase architecture and any constraints:**

---

You are a senior Java/Spring Boot engineer. Implement a **bulk operations feature** for the Product Inventory Tracker application.

### Codebase Architecture
- **Framework:** Spring Boot 3.2.5, Java 21, Maven, H2 in-memory database
- **Entity:** `Product` (JPA `@Entity`) — fields: `id` (Long), `name` (String), `price` (double), `category` (String), `available` (boolean). Has manual `equals()`/`hashCode()` on `id` only (Lombok intentionally avoided for JPA proxy compatibility).
- **DTO:** `ProductDTO` — a Java `record` used as an immutable data carrier. All service methods return `List<ProductDTO>`.
- **Repository:** `ProductRepository` extends `JpaRepository<Product, Long>` — uses only built-in methods (`findAll()`, `findById()`, `save()`, `deleteById()`, `deleteAllById()`). No custom queries.
- **Service:** `ProductService` — contains filtering methods (`getProductsByCategory`, `getProductsByPriceRange`, `getProductsByAvailability`) using Java Stream API. Includes input validation with `IllegalArgumentException`. Uses a private `convertToDTO()` helper for entity-to-DTO mapping.
- **Tests:** `ProductServiceTest` uses `@ExtendWith(MockitoExtension.class)` with `@Mock`/`@InjectMocks`. Mock data (20 products across 7 categories) is set up in `@BeforeEach` using `lenient().when()`. Tests are organized with `@Nested` classes and `@DisplayName`.
- **No controller layer exists yet** — there are no REST endpoints currently.

### Feature Requirements
Implement the following three bulk operations in the **service layer**:

1. **Bulk Price Update** — `updatePricesByCategory(String category, double percentageChange)`
   - Update prices of all products in a given category by a percentage (positive = increase, negative = discount).
   - Validate: category must not be null, percentage must be between -100 and +1000.
   - Return the list of updated `ProductDTO` objects.

2. **Bulk Category Change** — `updateCategory(String oldCategory, String newCategory)`
   - Change all products from one category to another.
   - Validate: neither category must be null, old category must exist.
   - Return the count of updated products.

3. **Bulk Deletion** — `deleteProductsByCategory(String category)`
   - Delete all products matching a given category.
   - Validate: category must not be null.
   - Return the count of deleted products.

### Constraints
- Follow the existing code patterns: constructor injection, Stream API for processing, `convertToDTO()` for mapping, `IllegalArgumentException` for validation errors.
- Use `JpaRepository` built-in methods only (`saveAll()`, `deleteAll()`, `findAll()`). Do not add custom repository queries.
- Each method must have comprehensive unit tests covering: happy path, edge cases (empty results, boundary values), and validation failures.
- Tests must follow the existing structure: `@Nested` classes, `@DisplayName`, and use the shared `@BeforeEach` mock setup.
- Do NOT create a controller layer — this is service-layer only.
- Do NOT introduce Lombok on the entity class.

---

## 3. Collaboration Approach

**How would you iterate and collaborate with the AI tool to implement this feature?**

### Step 1: Research
- Ask Copilot to read the entire codebase and provide a summary of the architecture, layers, patterns, and conventions in use.
- Understand how existing service methods handle validation, streaming, DTO conversion, and error handling.
- Identify which `JpaRepository` built-in methods are available for bulk mutations (`saveAll()`, `deleteAll()`, `deleteAllById()`).
- Review the test structure to understand how mocks are set up and how assertions are written.

### Step 2: Planning
- Break the feature into discrete tasks: bulk price update, bulk category change, bulk deletion.
- For each task, define the method signature, input validation rules, expected return type, and edge cases.
- Decide on the order of implementation — start with the simplest (deletion) and build up to the most complex (price update with percentage calculation).
- Plan the test cases upfront: happy path, empty results, boundary values, validation failures, and repository interaction verification.

### Step 3: Ask Clarifying Doubts
- Before any code is written, ask Copilot to clarify potential ambiguities:
  - "Should bulk price update persist changes to the database or just return modified DTOs?"
  - "Should bulk deletion throw an exception if the category doesn't exist, or return zero?"
  - "For percentage change, should -100% set the price to 0 or be rejected as invalid?"
- This prevents rework later and ensures the implementation matches the intended behaviour.

### Step 4: Implementation
- Have Copilot implement each method one at a time, reviewing the generated code after each.
- Verify validation logic, Stream API usage, and repository method calls match existing patterns.
- Write unit tests alongside each method — not as an afterthought — to catch issues immediately.
- Run the full test suite after each method to ensure nothing is broken.

### Step 5: Iterate
- Review the complete implementation holistically — check for consistency in naming, comments, and error messages.
- Ask Copilot to identify any missing edge case tests or untested code paths.
- Refactor if needed: eliminate duplication, improve readability, ensure `verify()` assertions confirm correct repository interactions.
- Run the final test suite, confirm zero failures, and validate no dead code or unused imports remain.
