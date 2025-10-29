package dh12c2.hieu806.baitaplon.repository;

import dh12c2.hieu806.baitaplon.entity.CartItem;
import dh12c2.hieu806.baitaplon.entity.Product;
import dh12c2.hieu806.baitaplon.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    // 🔹 Lấy tất cả sản phẩm trong giỏ của user
    List<CartItem> findByUser(User user);

    // 🔹 Tìm một item trong giỏ theo user + product (cũ)
    Optional<CartItem> findByUserAndProduct(User user, Product product);

    // 🔹 Tìm item theo user + product + size (mới, chính xác hơn)
    Optional<CartItem> findByUserAndProductAndSize(User user, Product product, String size);
}
