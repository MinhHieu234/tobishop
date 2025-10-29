package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.dto.ProductDTO;
import dh12c2.hieu806.baitaplon.entity.Product;
import dh12c2.hieu806.baitaplon.repository.ProductRepository;
import dh12c2.hieu806.baitaplon.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/public/products")
@CrossOrigin(origins = "http://localhost:3000")
public class PublicProductController {

    private final ProductService productService;
    private final ProductRepository productRepository;

    public PublicProductController(ProductService productService, ProductRepository productRepository) {
        this.productService = productService;
        this.productRepository = productRepository;
    }

    // 🧩 Chuẩn hóa tiếng Việt (bỏ dấu, viết thường)
    private String normalizeText(String input) {
        if (input == null) return "";
        String temp = Normalizer.normalize(input, Normalizer.Form.NFD);
        return temp.replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase()
                .trim();
    }

    // ✅ API: Lấy danh sách sản phẩm (lọc + phân trang: 6 sản phẩm/trang)
    @GetMapping
    public ResponseEntity<?> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String subCategory,
            @RequestParam(required = false) String keyword
    ) {
        try {
            final int limit = 6; // ✅ 6 sản phẩm / trang
            List<Product> allProducts = productRepository.findAll();

            // 🔍 Lọc dữ liệu theo category, subCategory, keyword
            List<Product> filtered = allProducts.stream()
                    .filter(p -> {
                        boolean match = true;

                        // Lọc theo category
                        if (category != null && !category.isBlank()) {
                            String normalizedCat = normalizeText(category);
                            match = p.getCategory() != null &&
                                    normalizeText(p.getCategory().getName()).contains(normalizedCat);
                        }

                        // Lọc theo subCategory
                        if (match && subCategory != null && !subCategory.isBlank()) {
                            String normalizedSub = normalizeText(subCategory);
                            match = p.getDescription() != null &&
                                    normalizeText(p.getDescription()).contains(normalizedSub);
                        }

                        // Lọc theo keyword
                        if (match && keyword != null && !keyword.isBlank()) {
                            String normalizedKey = normalizeText(keyword);
                            match = normalizeText(p.getName()).contains(normalizedKey)
                                    || normalizeText(p.getDescription()).contains(normalizedKey);
                        }

                        return match;
                    })
                    .collect(Collectors.toList());

            // 📊 Tổng số sản phẩm
            int totalElements = filtered.size();
            int totalPages = (int) Math.ceil((double) totalElements / limit);

            // 🧾 Cắt theo trang
            int start = Math.max(0, page * limit);
            int end = Math.min(start + limit, totalElements);

            List<ProductDTO> items = filtered.subList(start, end).stream()
                    .map(ProductDTO::fromEntity)
                    .collect(Collectors.toList());

            // ✅ Trả về JSON
            Map<String, Object> response = new HashMap<>();
            response.put("items", items);
            response.put("page", page);
            response.put("limit", limit);
            response.put("totalPages", totalPages);
            response.put("totalElements", totalElements);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Đã xảy ra lỗi: " + e.getMessage()));
        }
    }

    // ✅ API: Lấy chi tiết sản phẩm theo ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id) {
        try {
            Product product = productService.getById(id);
            if (product == null) {
                return ResponseEntity.status(404)
                        .body(Map.of("error", "Không tìm thấy sản phẩm #" + id));
            }
            return ResponseEntity.ok(ProductDTO.fromEntity(product));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Lỗi khi truy vấn sản phẩm #" + id + ": " + e.getMessage()));
        }
    }
}
