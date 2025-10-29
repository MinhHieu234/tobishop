package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.entity.Order;
import dh12c2.hieu806.baitaplon.repository.OrderRepository;
import dh12c2.hieu806.baitaplon.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/public/orders")
@CrossOrigin(origins = "*")
public class PublicOrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepo;

    public PublicOrderController(OrderService orderService, OrderRepository orderRepo) {
        this.orderService = orderService;
        this.orderRepo = orderRepo;
    }

    /**
     * ✅ API public cho phép React kiểm tra trạng thái đơn hàng
     * - /api/public/orders/8/status           → theo ID thật trong DB
     * - /api/public/orders/status/momo/xxx    → theo mã MoMo (đổi route để tránh trùng)
     */

    // 🧩 Kiểm tra theo ID thật trong DB
    @GetMapping("/{id}/status")
    public ResponseEntity<?> getOrderStatus(@PathVariable Long id) {
        try {
            Order order = orderService.findById(id);
            Map<String, Object> res = new HashMap<>();
            res.put("orderId", order.getId());
            res.put("status", order.getStatus().name());
            res.put("totalPrice", order.getTotalPrice());
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            return ResponseEntity.status(404).body(Map.of(
                    "error", "❌ Không tìm thấy đơn hàng ID: " + id
            ));
        }
    }

    // 🧩 Kiểm tra theo momo_order_id — đổi đường dẫn tránh trùng
    @GetMapping("/status/momo/{momoOrderId}")
    public ResponseEntity<?> getMomoOrderStatus(@PathVariable String momoOrderId) {
        System.out.println("🔎 [PublicOrderController] Kiểm tra trạng thái MoMo: " + momoOrderId);

        Order order = orderRepo.findAll().stream()
                .filter(o -> momoOrderId.equals(o.getMomoOrderId()))
                .findFirst()
                .orElse(null);

        if (order == null) {
            System.out.println("⚠️ Không tìm thấy đơn hàng MoMo: " + momoOrderId);
            return ResponseEntity.status(404).body(Map.of(
                    "error", "Không tìm thấy đơn hàng MoMo: " + momoOrderId
            ));
        }

        Map<String, Object> res = new HashMap<>();
        res.put("orderId", order.getId());
        res.put("momoOrderId", order.getMomoOrderId());
        res.put("status", order.getStatus().name());
        res.put("totalPrice", order.getTotalPrice());

        return ResponseEntity.ok(res);
    }
}
