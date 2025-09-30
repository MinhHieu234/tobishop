package dh12c2.hieu806.baitaplon.dto;

import dh12c2.hieu806.baitaplon.entity.OrderItem;

public class OrderItemDTO {
    private Long productId;
    private String productName;
    private int quantity;
    private Double price;

    // ===== Constructor =====
    public OrderItemDTO(Long productId, String productName, int quantity, Double price) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
    }

    // ===== Getters =====
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public Double getPrice() { return price; }

    // ===== Convert Entity -> DTO =====
    public static OrderItemDTO fromEntity(OrderItem item) {
        return new OrderItemDTO(
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),   // quantity trước
                item.getPrice()       // price sau
        );
    }
}
