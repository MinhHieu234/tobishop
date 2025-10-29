package dh12c2.hieu806.baitaplon.repository;

import dh12c2.hieu806.baitaplon.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * 🔍 Tìm kiếm danh mục theo tên (không phân biệt hoa thường).
     *
     * @param keyword từ khóa tìm kiếm
     * @return danh sách Category có chứa keyword trong tên
     */
    List<Category> findByNameContainingIgnoreCase(String keyword);

    /**
     * ✅ Tìm danh mục trùng chính xác tên (không phân biệt hoa thường).
     *
     * @param name tên danh mục
     * @return Category nếu tìm thấy, null nếu không
     */
    Category findByNameIgnoreCase(String name);

    /**
     * ✅ Kiểm tra tên danh mục đã tồn tại (không phân biệt hoa thường).
     *
     * @param name tên danh mục
     * @return true nếu tồn tại, false nếu chưa
     */
    boolean existsByNameIgnoreCase(String name);
}
