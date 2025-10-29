package dh12c2.hieu806.baitaplon.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "cart_items")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 🔹 User sở hữu giỏ hàng
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // 🔹 Sản phẩm trong giỏ
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    // 🔹 Số lượng
    private int quantity;

    // 🔹 Size sản phẩm (nếu có)
    @Column(length = 10)
    private String size;

    // ===== Getters & Setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
}
