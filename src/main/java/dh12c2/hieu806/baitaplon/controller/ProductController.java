package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.dto.ProductDTO;
import dh12c2.hieu806.baitaplon.dto.ProductRequest;
import dh12c2.hieu806.baitaplon.entity.Product;
import dh12c2.hieu806.baitaplon.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/products")
@CrossOrigin(origins = "http://localhost:3000")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // ================== LẤY DANH SÁCH ==================
    @GetMapping
    public ResponseEntity<?> getAll() {
        try {
            List<ProductDTO> result = productService.getAll()
                    .stream()
                    .map(ProductDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Không thể lấy danh sách sản phẩm: " + e.getMessage()));
        }
    }

    // ================== LẤY THEO ID ==================
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            Product product = productService.getById(id);
            if (product == null)
                return ResponseEntity.status(404).body(Map.of("error", "Không tìm thấy sản phẩm #" + id));

            return ResponseEntity.ok(ProductDTO.fromEntity(product));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================== THÊM MỚI ==================
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> add(@Valid @RequestBody ProductRequest req) {
        try {
            Product p = new Product();
            p.setName(req.getName());
            p.setDescription(req.getDescription());
            p.setPrice(req.getPrice());
            p.setImageUrl(req.getImageUrl());
            p.setColor(req.getColor());
            p.setSize(req.getSize());
            p.setStock(req.getStock());

            Product saved = productService.add(p, req.getCategoryId());
            return ResponseEntity.ok(ProductDTO.fromEntity(saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================== CẬP NHẬT ==================
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody ProductRequest req) {
        try {
            Product existing = productService.getById(id);
            if (existing == null)
                return ResponseEntity.status(404).body(Map.of("error", "Không tìm thấy sản phẩm #" + id));

            existing.setName(req.getName());
            existing.setDescription(req.getDescription());
            existing.setPrice(req.getPrice());
            existing.setImageUrl(req.getImageUrl());
            existing.setColor(req.getColor());
            existing.setSize(req.getSize());
            existing.setStock(req.getStock());

            Product updated = productService.update(id, existing, req.getCategoryId());
            return ResponseEntity.ok(ProductDTO.fromEntity(updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================== XÓA ==================
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            productService.delete(id);
            return ResponseEntity.ok(Map.of("message", "Xóa sản phẩm thành công"));
        } catch (Exception e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }

    // ================== CẬP NHẬT TỒN KHO ==================
    @PutMapping("/{id}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateStock(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            Object stockObj = body.get("stock");
            if (stockObj == null)
                return ResponseEntity.badRequest().body(Map.of("error", "Thiếu trường 'stock'"));

            int newStock = (stockObj instanceof Number) ? ((Number) stockObj).intValue() : -1;
            if (newStock < 0)
                return ResponseEntity.badRequest().body(Map.of("error", "Số lượng không hợp lệ"));

            Product updated = productService.updateStock(id, newStock);
            return ResponseEntity.ok(Map.of(
                    "message", "Cập nhật tồn kho thành công",
                    "id", updated.getId(),
                    "stock", updated.getStock()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================== TÌM KIẾM ==================
    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam String keyword) {
        try {
            List<Product> products = productService.searchByName(keyword);
            if (products.isEmpty()) return ResponseEntity.noContent().build();
            return ResponseEntity.ok(products.stream().map(ProductDTO::fromEntity).toList());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================== FILTER + SORT + PAGINATION ==================
    @GetMapping("/query")
    public ResponseEntity<?> queryProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) String size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String order,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int sizePage
    ) {
        try {
            List<Product> products = productService.getAll();

            // ===== FILTER =====
            Predicate<Product> filter = p -> true;
            if (name != null && !name.isBlank())
                filter = filter.and(p -> p.getName() != null &&
                        p.getName().toLowerCase().contains(name.toLowerCase()));
            if (minPrice != null)
                filter = filter.and(p -> p.getPrice() != null && p.getPrice() >= minPrice);
            if (maxPrice != null)
                filter = filter.and(p -> p.getPrice() != null && p.getPrice() <= maxPrice);
            if (color != null && !color.isBlank())
                filter = filter.and(p -> p.getColor() != null && p.getColor().equalsIgnoreCase(color));
            if (size != null && !size.isBlank())
                filter = filter.and(p -> p.getSize() != null && p.getSize().equalsIgnoreCase(size));
            if (categoryId != null)
                filter = filter.and(p -> p.getCategory() != null &&
                        p.getCategory().getId().equals(categoryId));

            // ===== SORT =====
            Comparator<Product> comparator = switch (sortBy.toLowerCase()) {
                case "price" -> Comparator.comparing(Product::getPrice, Comparator.nullsLast(Double::compareTo));
                case "stock" -> Comparator.comparing(Product::getStock);
                case "name" -> Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER);
                default -> Comparator.comparing(Product::getId);
            };
            if ("desc".equalsIgnoreCase(order)) comparator = comparator.reversed();

            // ===== FILTER + SORT + PAGINATION =====
            List<ProductDTO> filtered = products.stream()
                    .filter(filter)
                    .sorted(comparator)
                    .map(ProductDTO::fromEntity)
                    .toList();

            int totalElements = filtered.size();
            int totalPages = (int) Math.ceil((double) totalElements / sizePage);

            int start = Math.max(0, Math.min(page * sizePage, totalElements));
            int end = Math.min(start + sizePage, totalElements);
            List<ProductDTO> paged = filtered.subList(start, end);

            return ResponseEntity.ok(Map.of(
                    "content", paged,
                    "page", page,
                    "size", sizePage,
                    "totalElements", totalElements,
                    "totalPages", totalPages
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
