package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.dto.ProductDTO;
import dh12c2.hieu806.baitaplon.entity.Product;
import dh12c2.hieu806.baitaplon.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    // ================== LẤY TẤT CẢ SẢN PHẨM ==================
    @GetMapping
    public List<ProductDTO> getAll() {
        return service.getAll().stream()
                .map(ProductDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // ================== LẤY CHI TIẾT 1 SẢN PHẨM ==================
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Product p = service.getById(id);
        if (p == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Product not found with id " + id));
        }
        return ResponseEntity.ok(ProductDTO.fromEntity(p));
    }

    // ================== THÊM SẢN PHẨM (ADMIN) ==================
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> add(@RequestBody Product p) {
        try {
            Product saved = service.save(p);
            return ResponseEntity.ok(ProductDTO.fromEntity(saved));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================== SỬA SẢN PHẨM (ADMIN) ==================
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Product p) {
        Product existing = service.getById(id);
        if (existing == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Product not found with id " + id));
        }

        try {
            existing.setName(p.getName());
            existing.setDescription(p.getDescription());
            existing.setPrice(p.getPrice());
            existing.setImageUrl(p.getImageUrl());
            existing.setColor(p.getColor());
            existing.setSize(p.getSize());
            existing.setStock(p.getStock());

            Product updated = service.save(existing);
            return ResponseEntity.ok(ProductDTO.fromEntity(updated));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================== XÓA SẢN PHẨM (ADMIN) ==================
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        Product existing = service.getById(id);
        if (existing == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Product not found with id " + id));
        }

        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
