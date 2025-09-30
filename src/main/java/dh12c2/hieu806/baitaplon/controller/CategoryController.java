package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.dto.CategoryDTO;
import dh12c2.hieu806.baitaplon.entity.Category;
import dh12c2.hieu806.baitaplon.service.CategoryService;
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
    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    // Lấy tất cả category
    @GetMapping
    public List<CategoryDTO> getAll() {
        return service.getAll().stream()
                .map(CategoryDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // Lấy chi tiết 1 category
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Category c = service.getById(id);
        if (c == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Category not found with id " + id));
        }
        return ResponseEntity.ok(CategoryDTO.fromEntity(c));
    }

    // Thêm category (ADMIN)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> add(@RequestBody Category c) {
        return ResponseEntity.ok(CategoryDTO.fromEntity(service.save(c)));
    }

    // Sửa category (ADMIN)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Category c) {
        Category existing = service.getById(id);
        if (existing == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Category not found with id " + id));
        }

        existing.setName(c.getName());
        existing.setDescription(c.getDescription());
        return ResponseEntity.ok(CategoryDTO.fromEntity(service.save(existing)));
    }

    // Xóa category (ADMIN)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        Category existing = service.getById(id);
        if (existing == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Category not found with id " + id));
        }

        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
