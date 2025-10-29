package dh12c2.hieu806.baitaplon.dto;

import dh12c2.hieu806.baitaplon.entity.CartItem;
import java.util.List;
import java.util.stream.Collectors;

public class CartDTO {
    private List<CartItemDTO> items;
    private double total;

    // ===== Constructor 1: tự tính tổng =====
    public CartDTO(List<CartItemDTO> items) {
        this.items = items != null ? items : List.of();
        this.total = this.items.stream()
                .mapToDouble(CartItemDTO::getTotalPrice)
                .sum();
    }

    // ===== Constructor 2: truyền tổng vào =====
    public CartDTO(List<CartItemDTO> items, double total) {
        this.items = items != null ? items : List.of();
        this.total = total;
    }

    // ✅ Hàm tiện ích: tạo CartDTO trực tiếp từ List<CartItem>
    public static CartDTO fromEntities(List<CartItem> entities) {
        if (entities == null || entities.isEmpty()) {
            return new CartDTO(List.of(), 0);
        }

        List<CartItemDTO> itemDTOs = entities.stream()
                .map(CartItemDTO::fromEntity)
                .collect(Collectors.toList());

        double total = itemDTOs.stream()
                .mapToDouble(CartItemDTO::getTotalPrice)
                .sum();

        return new CartDTO(itemDTOs, total);
    }

    // ===== Getters & Setters =====
    public List<CartItemDTO> getItems() {
        return items;
    }

    public void setItems(List<CartItemDTO> items) {
        this.items = items;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }
}
