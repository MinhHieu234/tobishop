package dh12c2.hieu806.baitaplon.service;

import dh12c2.hieu806.baitaplon.entity.Category;
import dh12c2.hieu806.baitaplon.entity.Product;
import dh12c2.hieu806.baitaplon.repository.CategoryRepository;
import dh12c2.hieu806.baitaplon.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;

    public ProductService(ProductRepository productRepo, CategoryRepository categoryRepo) {
        this.productRepo = productRepo;
        this.categoryRepo = categoryRepo;
    }

    // ================== HỖ TRỢ ==================
    private Product findProductById(Long id) {
        return productRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("❌ Product not found with id: " + id));
    }

    private Category findCategoryById(Long categoryId) {
        return categoryRepo.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("❌ Category not found with id: " + categoryId));
    }

    private void validateProduct(Product p) {
        if (p.getName() == null || p.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("❌ Product name cannot be empty");
        }
        if (p.getPrice() == null || p.getPrice() <= 0) {
            throw new IllegalArgumentException("❌ Price must be greater than 0");
        }
        if (p.getStock() < 0) {
            throw new IllegalArgumentException("❌ Stock cannot be negative");
        }

        // Chuẩn hóa dữ liệu chuỗi
        p.setName(p.getName().trim());
        if (p.getDescription() != null) p.setDescription(p.getDescription().trim());
        if (p.getColor() != null) p.setColor(p.getColor().trim());
        if (p.getSize() != null) p.setSize(p.getSize().trim());
    }

    // ================== LẤY DANH SÁCH ==================
    public List<Product> getAll() {
        return productRepo.findAll();
    }

    public Product getById(Long id) {
        return findProductById(id);
    }

    // ================== THÊM MỚI ==================
    public Product add(Product p, Long categoryId) {
        if (p.getId() != null) {
            throw new IllegalArgumentException("❌ Không được truyền ID khi thêm mới sản phẩm");
        }
        validateProduct(p);
        p.setCategory(findCategoryById(categoryId));
        return productRepo.save(p);
    }

    // ================== CẬP NHẬT ==================
    public Product update(Long id, Product p, Long categoryId) {
        Product existing = findProductById(id);
        validateProduct(p);

        existing.setName(p.getName());
        existing.setDescription(p.getDescription());
        existing.setPrice(p.getPrice());
        existing.setImageUrl(p.getImageUrl());
        existing.setColor(p.getColor());
        existing.setSize(p.getSize());
        existing.setStock(p.getStock());

        if (categoryId != null) {
            existing.setCategory(findCategoryById(categoryId));
        }

        return productRepo.save(existing);
    }

    // ================== XÓA ==================
    public void delete(Long id) {
        Product existing = findProductById(id);
        productRepo.delete(existing);
    }

    // ================== TÌM KIẾM ==================
    public List<Product> getByCategory(Long categoryId) {
        return productRepo.findByCategory(findCategoryById(categoryId));
    }

    public List<Product> searchByName(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("❌ Keyword cannot be empty");
        }
        return productRepo.findByNameContainingIgnoreCase(keyword.trim());
    }

    // ================== PHÂN TRANG ==================
    public Page<Product> getAllPaged(Pageable pageable) {
        return productRepo.findAll(pageable);
    }

    public Page<Product> getByCategoryPaged(Long categoryId, Pageable pageable) {
        return productRepo.findByCategory(findCategoryById(categoryId), pageable);
    }

    // ================== LƯU SẢN PHẨM ==================
    public Product save(Product product) {
        validateProduct(product);
        return productRepo.save(product);
    }

    // ================== CẬP NHẬT TỒN KHO (CHO ADMIN) ==================
    public Product updateStock(Long id, int newStock) {
        if (newStock < 0) {
            throw new IllegalArgumentException("❌ Stock cannot be negative");
        }

        Product product = findProductById(id);
        product.setStock(newStock);
        return productRepo.save(product);
    }
}
