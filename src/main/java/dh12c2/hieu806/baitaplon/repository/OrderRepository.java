package dh12c2.hieu806.baitaplon.repository;

import dh12c2.hieu806.baitaplon.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;



public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserId(Long userId);
}
