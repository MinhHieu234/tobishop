package dh12c2.hieu806.baitaplon.dto;

import dh12c2.hieu806.baitaplon.entity.CartItem;

public class CartItemDTO {
    private Long id;
    private Long productId;
    private String productName;
    private double productPrice;
    private int quantity;
    private String size;

    // ✅ Constructor mặc định
    public CartItemDTO() {}

    // ✅ Constructor nhận CartItem entity (fix lỗi .map(CartItemDTO::new))
    public CartItemDTO(CartItem entity) {
        this.id = entity.getId();
        this.productId = entity.getProduct().getId();
        this.productName = entity.getProduct().getName();
        this.productPrice = entity.getProduct().getPrice();
        this.quantity = entity.getQuantity();
        this.size = entity.getSize();
    }

    // ✅ Hoặc vẫn giữ thêm static factory method (tùy bạn)
    public static CartItemDTO fromEntity(CartItem entity) {
        return new CartItemDTO(entity);
    }

    public double getTotalPrice() {
        return productPrice * quantity;
    }

    // ===== Getters & Setters =====
    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public double getProductPrice() { return productPrice; }
    public int getQuantity() { return quantity; }
    public String getSize() { return size; }

    public void setId(Long id) { this.id = id; }
    public void setProductId(Long productId) { this.productId = productId; }
    public void setProductName(String productName) { this.productName = productName; }
    public void setProductPrice(double productPrice) { this.productPrice = productPrice; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setSize(String size) { this.size = size; }
}
