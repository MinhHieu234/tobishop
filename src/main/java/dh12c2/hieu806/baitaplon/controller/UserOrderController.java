package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.dto.*;
import dh12c2.hieu806.baitaplon.entity.*;
import dh12c2.hieu806.baitaplon.service.MomoService;
import dh12c2.hieu806.baitaplon.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class UserOrderController {

    private final OrderService orderService;
    private final MomoService momoService;

    public UserOrderController(OrderService orderService, MomoService momoService) {
        this.orderService = orderService;
        this.momoService = momoService;
    }

    // ================== 🛒 GIỎ HÀNG ==================
    @GetMapping("/cart/{userId}")
    public ResponseEntity<?> getCart(@PathVariable Long userId) {
        try {
            CartDTO cart = orderService.getCart(userId);
            return ResponseEntity.ok(cart);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/cart/{userId}/add")
    public ResponseEntity<?> addToCart(
            @PathVariable Long userId,
            @RequestParam Long productId,
            @RequestParam int qty) {
        try {
            CartItem item = orderService.addToCart(userId, productId, qty);
            return ResponseEntity.ok(CartItemDTO.fromEntity(item));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/cart/{userId}/update")
    public ResponseEntity<?> updateCartItem(
            @PathVariable Long userId,
            @RequestParam Long productId,
            @RequestParam int qty) {
        try {
            CartItem item = orderService.updateCartItem(userId, productId, qty);
            return ResponseEntity.ok(CartItemDTO.fromEntity(item));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/cart/{userId}/remove")
    public ResponseEntity<?> removeFromCart(
            @PathVariable Long userId,
            @RequestParam Long productId) {
        try {
            orderService.removeFromCart(userId, productId);
            return ResponseEntity.ok(Map.of("message", "Removed product " + productId + " from cart"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================== 💳 THANH TOÁN ==================
    @PostMapping("/{userId}/checkout")
    public ResponseEntity<?> placeOrder(
            @PathVariable Long userId,
            @RequestBody Map<String, Object> payload) {
        try {
            // ✅ Nhận paymentMethod từ JSON body
            String paymentMethod = payload.getOrDefault("paymentMethod", "cod").toString();
            System.out.println("🧾 [Checkout] userId=" + userId + ", method=" + paymentMethod);

            Map<String, Object> result = orderService.placeOrder(userId, paymentMethod);

            // ✅ Nếu là MoMo => trả về payUrl để frontend redirect
            if ("momo".equalsIgnoreCase(paymentMethod) && result.containsKey("payUrl")) {
                return ResponseEntity.ok(result);
            }

            // ✅ Nếu là COD => trả về thông báo đơn hàng thành công
            return ResponseEntity.ok(Map.of(
                    "message", "Đặt hàng COD thành công!",
                    "orderId", result.get("orderId"),
                    "status", "PAID"
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================== 📦 LỊCH SỬ ĐƠN HÀNG ==================
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getOrdersByUser(@PathVariable Long userId) {
        try {
            return ResponseEntity.ok(orderService.getOrderHistoryDTO(userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/detail/{orderId}")
    public ResponseEntity<?> getOrderDetail(
            @PathVariable Long orderId,
            @RequestParam Long userId) {
        try {
            return ResponseEntity.ok(orderService.getOrderDetailDTO(orderId, userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================== 🔁 THANH TOÁN LẠI ==================
    @PostMapping("/{orderId}/retry-payment")
    public ResponseEntity<?> retryPayment(
            @PathVariable Long orderId,
            @RequestParam(defaultValue = "momo") String paymentMethod) {
        try {
            Order order = orderService.findById(orderId);

            if (order == null) {
                return ResponseEntity.status(404)
                        .body(Map.of("error", "Không tìm thấy đơn hàng #" + orderId));
            }

            if (order.getStatus() == OrderStatus.PAID) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Đơn hàng này đã được thanh toán."));
            }

            if ("momo".equalsIgnoreCase(paymentMethod)) {
                String payUrl = momoService.createPayment(order.getId(), order.getTotalPrice());
                return ResponseEntity.ok(Map.of(
                        "message", "Tạo link thanh toán lại thành công",
                        "payUrl", payUrl
                ));
            }

            orderService.updateStatus(orderId, OrderStatus.PENDING);
            return ResponseEntity.ok(Map.of("message", "Đơn hàng đã được chuyển về trạng thái chờ xử lý."));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
