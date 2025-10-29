package dh12c2.hieu806.baitaplon.service;

import dh12c2.hieu806.baitaplon.entity.Category;
import dh12c2.hieu806.baitaplon.repository.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository repo;

    public CategoryService(CategoryRepository repo) {
        this.repo = repo;
    }

    // ================== LẤY TẤT CẢ ==================
    public List<Category> getAll() {
        return repo.findAll();
    }

    // ================== LẤY THEO ID ==================
    public Category getById(Long id) {
        return repo.findById(id).orElse(null);
    }

    // ================== LƯU (THÊM / CẬP NHẬT) ==================
    public Category save(Category c) {
        // 🔍 Kiểm tra trùng tên nhưng bỏ qua chính nó
        Category existing = repo.findByNameIgnoreCase(c.getName());
        if (existing != null && !existing.getId().equals(c.getId())) {
            throw new RuntimeException("❌ Category name already exists: " + c.getName());
        }

        return repo.save(c);
    }

    // ================== XÓA ==================
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("❌ Category not found with id: " + id);
        }
        repo.deleteById(id);
    }

    // ================== TÌM KIẾM ==================
    public List<Category> searchByName(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("❌ Keyword cannot be empty");
        }
        return repo.findByNameContainingIgnoreCase(keyword.trim());
    }

    // ================== PHÂN TRANG ==================
    public Page<Category> getAllPaged(Pageable pageable) {
        return repo.findAll(pageable);
    }
}
