package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.dto.CategoryDTO;
import dh12c2.hieu806.baitaplon.dto.ProductDTO;
import dh12c2.hieu806.baitaplon.entity.Category;
import dh12c2.hieu806.baitaplon.service.CategoryService;
import dh12c2.hieu806.baitaplon.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
public class CategoryController {
    private final CategoryService categoryService;
    private final ProductService productService;

    public CategoryController(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    // ================== GET ALL ==================
    @GetMapping
    public ResponseEntity<?> getAll() {
        List<CategoryDTO> categories = categoryService.getAll().stream()
                .map(CategoryDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(categories);
    }

    // ================== GET ALL (PAGED) ==================
    @GetMapping("/paged")
    public ResponseEntity<?> getAllPaged(Pageable pageable) {
        Page<Category> page = categoryService.getAllPaged(pageable);
        return ResponseEntity.ok(Map.of(
                "content", page.map(CategoryDTO::fromEntity).getContent(),
                "page", page.getNumber(),
                "size", page.getSize(),
                "totalElements", page.getTotalElements(),
                "totalPages", page.getTotalPages()
        ));
    }

    // ================== GET BY ID ==================
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Category c = categoryService.getById(id);
        if (c == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Category not found with id " + id));
        }
        return ResponseEntity.ok(CategoryDTO.fromEntity(c));
    }

    // ================== GET PRODUCTS BY CATEGORY ==================
    @GetMapping("/{id}/products")
    public ResponseEntity<?> getProductsByCategory(@PathVariable Long id) {
        Category c = categoryService.getById(id);
        if (c == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Category not found with id " + id));
        }

        List<ProductDTO> products = c.getProducts().stream()
                .map(ProductDTO::fromEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(products);
    }

    // ================== ADD (ADMIN) ==================
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> add(@RequestBody Category c) {
        if (c.getName() == null || c.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Category name cannot be empty"));
        }
        return ResponseEntity.ok(CategoryDTO.fromEntity(categoryService.save(c)));
    }

    // ================== UPDATE (ADMIN) ==================
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Category c) {
        Category existing = categoryService.getById(id);
        if (existing == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Category not found with id " + id));
        }

        existing.setName(c.getName());
        existing.setDescription(c.getDescription());
        return ResponseEntity.ok(CategoryDTO.fromEntity(categoryService.save(existing)));
    }

    // ================== DELETE (ADMIN) ==================
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        Category existing = categoryService.getById(id);
        if (existing == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Category not found with id " + id));
        }

        categoryService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Category deleted successfully"));
    }

    // ================== SEARCH ==================
    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam String keyword) {
        List<Category> categories = categoryService.searchByName(keyword);
        if (categories.isEmpty()) {
            return ResponseEntity.status(404)
                    .body(Map.of("error", "No categories found with keyword: " + keyword));
        }
        return ResponseEntity.ok(
                categories.stream()
                        .map(CategoryDTO::fromEntity)
                        .collect(Collectors.toList())
        );
    }
}
