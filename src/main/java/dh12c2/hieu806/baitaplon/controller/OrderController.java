package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.dto.OrderDTO;
import dh12c2.hieu806.baitaplon.entity.CartItem;
import dh12c2.hieu806.baitaplon.entity.Order;
import dh12c2.hieu806.baitaplon.service.MomoService;
import dh12c2.hieu806.baitaplon.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {
    private final OrderService orderService;
    private final MomoService momoService;

    public OrderController(OrderService orderService, MomoService momoService) {
        this.orderService = orderService;
        this.momoService = momoService;
    }

    // ================== GIỎ HÀNG ==================
    @GetMapping("/cart/{userId}")
    public ResponseEntity<?> getCart(@PathVariable Long userId) {
        try {
            List<CartItem> cart = orderService.getCart(userId);
            return ResponseEntity.ok(cart.stream().map(ci -> Map.of(
                    "productId", ci.getProduct().getId(),
                    "productName", ci.getProduct().getName(),
                    "quantity", ci.getQuantity(),
                    "price", ci.getProduct().getPrice()
            )).collect(Collectors.toList()));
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
            return ResponseEntity.ok(Map.of(
                    "productId", item.getProduct().getId(),
                    "productName", item.getProduct().getName(),
                    "quantity", item.getQuantity(),
                    "price", item.getProduct().getPrice()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================== CHECKOUT ==================
    @PostMapping("/{userId}/checkout")
    public ResponseEntity<?> placeOrder(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "cod") String paymentMethod) {
        try {
            Order order = orderService.placeOrder(userId);

            if ("momo".equalsIgnoreCase(paymentMethod)) {
                String payUrl = momoService.createPayment(order.getId(), order.getTotalPrice());
                return ResponseEntity.ok(Map.of(
                        "orderId", order.getId(),
                        "payUrl", payUrl,
                        "status", "pending"
                ));
            }

            orderService.updateStatus(order.getId(), "cod_confirmed");
            return ResponseEntity.ok(Map.of(
                    "message", "Đặt hàng COD thành công!",
                    "orderId", order.getId(),
                    "status", "cod_confirmed"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================== PAY AGAIN ==================
    @PostMapping("/{orderId}/pay-again")
    public ResponseEntity<?> payAgain(@PathVariable Long orderId) {
        try {
            Order order = orderService.findById(orderId);

            if ("paid_momo".equalsIgnoreCase(order.getStatus())) {
                return ResponseEntity.ok(Map.of("message", "Đơn hàng này đã thanh toán thành công!"));
            }

            orderService.updateStatus(orderId, "pending");
            String payUrl = momoService.createPayment(orderId, order.getTotalPrice());

            return ResponseEntity.ok(Map.of(
                    "orderId", orderId,
                    "payUrl", payUrl,
                    "status", "pending"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================== ADMIN ==================
    @GetMapping("/admin")
    public ResponseEntity<?> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders()
                .stream().map(OrderDTO::fromEntity).toList());
    }

    @PutMapping("/admin/{orderId}")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long orderId,
            @RequestParam String status) {
        try {
            Order order = orderService.updateStatus(orderId, status);
            return ResponseEntity.ok(OrderDTO.fromEntity(order));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================== USER ==================
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getOrdersByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getOrderHistoryDTO(userId));
    }

    @GetMapping("/detail/{orderId}")
    public ResponseEntity<?> getOrderDetail(
            @PathVariable Long orderId,
            @RequestParam Long userId) {
        try {
            return ResponseEntity.ok(orderService.getOrderDetailDTO(orderId, userId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================== MOMO CALLBACK ==================
    @GetMapping("/payment/momo/callback")
    public ResponseEntity<?> momoCallback(@RequestParam Map<String, String> params) {
        String resultCode = params.get("resultCode");
        String orderIdStr = params.get("orderId");

        if (orderIdStr == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Thiếu orderId"));
        }

        Long orderId = Long.parseLong(orderIdStr.split("_")[1]);
        if ("0".equals(resultCode)) {
            orderService.updateStatus(orderId, "paid_momo");
            return ResponseEntity.ok(Map.of("message", "Thanh toán MoMo thành công!"));
        } else {
            orderService.updateStatus(orderId, "failed_momo");
            return ResponseEntity.ok(Map.of("message", "Thanh toán MoMo thất bại hoặc bị hủy!"));
        }
    }

    // ================== MOMO IPN ==================
    @PostMapping("/payment/momo/ipn")
    public ResponseEntity<Map<String, Object>> momoIpn(@RequestBody Map<String, Object> body) {
        String orderIdStr = (String) body.get("orderId");

        if (orderIdStr != null) {
            Long orderId = Long.parseLong(orderIdStr.split("_")[1]);
            String resultCode = String.valueOf(body.get("resultCode"));

            if ("0".equals(resultCode)) {
                orderService.updateStatus(orderId, "paid_momo");
            } else {
                orderService.updateStatus(orderId, "failed_momo");
            }
        }

        return ResponseEntity.ok(Map.of("resultCode", 0, "message", "Received"));
    }
}
