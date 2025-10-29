package dh12c2.hieu806.baitaplon.repository;

import dh12c2.hieu806.baitaplon.entity.Order;
import dh12c2.hieu806.baitaplon.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // 🔹 Lấy danh sách đơn hàng theo ID người dùng
    List<Order> findByUserId(Long userId);

    // 🔹 Lấy danh sách đơn hàng theo entity User
    List<Order> findByUser(User user);

    // 🔹 Tìm đơn hàng theo mã MoMo (momo_order_id)
    Optional<Order> findByMomoOrderId(String momoOrderId);

    // 🧾 Thống kê số lượng đơn hàng theo trạng thái
    @Query("""
        SELECT new map(o.status as status, COUNT(o.id) as count)
        FROM Order o
        GROUP BY o.status
    """)
    List<Map<String, Object>> countOrdersByStatus();

    // 💰 Thống kê doanh thu theo tháng (chỉ tính đơn hàng hoàn thành)
    @Query("""
        SELECT new map(
            FUNCTION('MONTH', o.createdAt) as monthValue,
            SUM(o.totalPrice) as total
        )
        FROM Order o
        WHERE o.status = 'completed'
        GROUP BY FUNCTION('MONTH', o.createdAt)
        ORDER BY FUNCTION('MONTH', o.createdAt)
    """)
    List<Map<String, Object>> getRevenueByMonth();
}
