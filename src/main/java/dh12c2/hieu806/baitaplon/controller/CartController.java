package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.dto.CartDTO;
import dh12c2.hieu806.baitaplon.dto.CartItemDTO;
import dh12c2.hieu806.baitaplon.entity.CartItem;
import dh12c2.hieu806.baitaplon.entity.Product;
import dh12c2.hieu806.baitaplon.entity.User;
import dh12c2.hieu806.baitaplon.repository.CartItemRepository;
import dh12c2.hieu806.baitaplon.repository.ProductRepository;
import dh12c2.hieu806.baitaplon.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "http://localhost:3000")
public class CartController {

    private final CartItemRepository cartRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;

    public CartController(CartItemRepository cartRepo,
                          ProductRepository productRepo,
                          UserRepository userRepo) {
        this.cartRepo = cartRepo;
        this.productRepo = productRepo;
        this.userRepo = userRepo;
    }

    // ✅ 1️⃣ Thêm sản phẩm vào giỏ hàng
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestBody Map<String, Object> payload) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();

            if (username == null || username.equals("anonymousUser")) {
                return ResponseEntity.status(401).body(Map.of("error", "⚠️ Chưa đăng nhập hoặc token không hợp lệ"));
            }

            System.out.println("🧩 [TOKEN USER] " + username);
            System.out.println("📦 [PAYLOAD] " + payload);

            User user = userRepo.findByUsernameIgnoreCase(username)
                    .orElseThrow(() -> new IllegalArgumentException("❌ Không tìm thấy user: " + username));

            Long productId = Long.parseLong(payload.get("productId").toString());
            int quantity = Integer.parseInt(payload.get("quantity").toString());
            String size = payload.get("size") != null ? payload.get("size").toString() : null;

            Product product = productRepo.findById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("❌ Không tìm thấy sản phẩm ID " + productId));

            CartItem item = cartRepo.findByUserAndProductAndSize(user, product, size).orElse(null);
            if (item != null) {
                item.setQuantity(item.getQuantity() + quantity);
            } else {
                item = new CartItem();
                item.setUser(user);
                item.setProduct(product);
                item.setQuantity(quantity);
                item.setSize(size);
            }

            cartRepo.save(item);

            System.out.println("💾 [ADD CART SUCCESS] user=" + user.getUsername()
                    + ", product=" + product.getName()
                    + ", qty=" + item.getQuantity()
                    + ", size=" + size);

            return ResponseEntity.ok(Map.of(
                    "message", "✅ Đã thêm vào giỏ hàng",
                    "product", product.getName(),
                    "quantity", item.getQuantity()
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ✅ 2️⃣ Lấy giỏ hàng theo user hiện tại (trả về CartDTO)
    @GetMapping
    public ResponseEntity<?> getCartByUser() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();

            if (username == null || username.equals("anonymousUser")) {
                return ResponseEntity.status(401).body(Map.of("error", "⚠️ Chưa đăng nhập hoặc token không hợp lệ"));
            }

            System.out.println("🧩 [GET CART] USERNAME = " + username);

            User user = userRepo.findByUsernameIgnoreCase(username)
                    .orElseThrow(() -> new IllegalArgumentException("❌ Không tìm thấy user: " + username));

            List<CartItem> items = cartRepo.findByUser(user);

            System.out.println("🛒 [CART SIZE] = " + items.size());
            for (CartItem i : items) {
                System.out.println("➡️  Product: " + i.getProduct().getName() +
                        ", Qty: " + i.getQuantity() +
                        ", Size: " + i.getSize());
            }

            List<CartItemDTO> itemDTOs = items.stream()
                    .map(CartItemDTO::fromEntity)
                    .collect(Collectors.toList());

            CartDTO cartDTO = new CartDTO(itemDTOs);

            return ResponseEntity.ok(cartDTO);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ✅ 3️⃣ Xóa 1 sản phẩm khỏi giỏ
    @DeleteMapping("/remove/{id}")
    public ResponseEntity<?> removeItem(@PathVariable Long id) {
        try {
            cartRepo.deleteById(id);
            System.out.println("🗑️ [REMOVE CART ITEM] id=" + id);
            return ResponseEntity.ok(Map.of("message", "🗑️ Đã xóa sản phẩm khỏi giỏ hàng"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
