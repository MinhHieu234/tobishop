package dh12c2.hieu806.baitaplon.repository;

import dh12c2.hieu806.baitaplon.entity.CartItem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUserId(Long userId);
}

