package dh12c2.hieu806.baitaplon.service;

import dh12c2.hieu806.baitaplon.entity.CartItem;
import dh12c2.hieu806.baitaplon.entity.Product;
import dh12c2.hieu806.baitaplon.entity.User;
import dh12c2.hieu806.baitaplon.repository.CartItemRepository;
import dh12c2.hieu806.baitaplon.repository.ProductRepository;
import dh12c2.hieu806.baitaplon.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;

    public CartService(CartItemRepository cartRepo, ProductRepository productRepo, UserRepository userRepo) {
        this.cartRepo = cartRepo;
        this.productRepo = productRepo;
        this.userRepo = userRepo;
    }

    // ✅ Lấy giỏ hàng của user
    public List<CartItem> getCart(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("❌ User not found"));
        return cartRepo.findByUser(user);
    }

    // ✅ Thêm sản phẩm vào giỏ
    public CartItem addToCart(Long userId, Long productId, int qty) {
        if (qty <= 0) throw new IllegalArgumentException("❌ Quantity must be > 0");

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("❌ User not found"));
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("❌ Product not found"));

        return cartRepo.findByUserAndProduct(user, product)
                .map(existing -> {
                    existing.setQuantity(existing.getQuantity() + qty);
                    return cartRepo.save(existing);
                })
                .orElseGet(() -> {
                    CartItem item = new CartItem();
                    item.setUser(user);
                    item.setProduct(product);
                    item.setQuantity(qty);
                    return cartRepo.save(item);
                });
    }

    // ✅ Cập nhật số lượng
    public CartItem updateQuantity(Long cartItemId, int qty) {
        if (qty <= 0) throw new IllegalArgumentException("❌ Quantity must be > 0");
        CartItem item = cartRepo.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("❌ Cart item not found"));
        item.setQuantity(qty);
        return cartRepo.save(item);
    }

    // ✅ Xóa 1 sản phẩm
    public void removeItem(Long cartItemId) {
        cartRepo.deleteById(cartItemId);
    }

    // ✅ Xóa toàn bộ giỏ hàng
    public void clearCart(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("❌ User not found"));
        List<CartItem> cart = cartRepo.findByUser(user);
        cartRepo.deleteAll(cart);
    }
}
