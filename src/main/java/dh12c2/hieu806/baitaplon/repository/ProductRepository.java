package dh12c2.hieu806.baitaplon.repository;

import dh12c2.hieu806.baitaplon.entity.Category;
import dh12c2.hieu806.baitaplon.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // ✅ Lọc theo entity Category (dành cho Admin)
    List<Product> findByCategory(Category category);

    // ✅ Lọc theo tên category (chính xác 100%)
    List<Product> findByCategory_NameIgnoreCase(String categoryName);

    // ✅ Lọc theo tên category (tìm gần đúng — ví dụ: "áo" sẽ match "Áo Phông", "Áo Mùa Đông", ...)
    @Query("SELECT p FROM Product p WHERE LOWER(p.category.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Product> findByCategoryNameLikeIgnoreCase(@Param("name") String name);

    // ✅ Hỗ trợ phân trang
    Page<Product> findByCategory(Category category, Pageable pageable);

    // ✅ Tìm kiếm theo tên sản phẩm (dành cho ô tìm kiếm)
    List<Product> findByNameContainingIgnoreCase(String keyword);
}
