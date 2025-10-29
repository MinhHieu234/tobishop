package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.entity.Order;
import dh12c2.hieu806.baitaplon.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/public/orders/momo")
@CrossOrigin(origins = "http://localhost:3000")
public class PaymentPublicController {

    private final OrderService orderService;

    public PaymentPublicController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * ✅ API kiểm tra trạng thái đơn hàng MoMo
     * Ví dụ URL: /api/public/orders/momo/1760963837462_15/status
     */
    @GetMapping("/{momoOrderId}/status")
    public ResponseEntity<?> getPaymentStatus(@PathVariable String momoOrderId) {
        System.out.println("🔎 [MoMo Callback] Kiểm tra trạng thái thanh toán: " + momoOrderId);

        try {
            if (momoOrderId == null || momoOrderId.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Thiếu momoOrderId trong URL"));
            }

            // ✅ Tìm trực tiếp trong DB theo mã momo_order_id
            Order order = orderService.findByMomoOrderId(momoOrderId);

            System.out.println("✅ Trạng thái đơn hàng MoMo: " + order.getStatus().name());
            return ResponseEntity.ok(Map.of(
                    "momoOrderId", order.getMomoOrderId(),
                    "status", order.getStatus().name(),
                    "totalPrice", order.getTotalPrice(),
                    "createdAt", order.getCreatedAt().toString()
            ));

        } catch (IllegalArgumentException e) {
            System.err.println("⚠️ Không tìm thấy đơn hàng MoMo: " + momoOrderId);
            return ResponseEntity.status(404).body(Map.of(
                    "error", "Không tìm thấy đơn hàng MoMo trong hệ thống",
                    "message", e.getMessage(),
                    "momoOrderId", momoOrderId
            ));

        } catch (Exception e) {
            System.err.println("❌ Lỗi server khi xử lý callback: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", e.getMessage(),
                    "message", "Server gặp lỗi khi kiểm tra trạng thái đơn hàng"
            ));
        }
    }
}
