package dh12c2.hieu806.baitaplon.repository;

import dh12c2.hieu806.baitaplon.entity.Review;
import dh12c2.hieu806.baitaplon.entity.User;
import dh12c2.hieu806.baitaplon.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByProduct(Product product);

    boolean existsByProductAndUser(Product product, User user);

    // Kiểm tra người dùng đã mua sản phẩm này chưa
    @Query("""
        SELECT COUNT(oi) > 0 FROM OrderItem oi
        WHERE oi.order.user.id = :userId AND oi.product.id = :productId
    """)
    boolean hasUserPurchasedProduct(Long userId, Long productId);
}
