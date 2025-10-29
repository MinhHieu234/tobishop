package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.service.MomoService;
import dh12c2.hieu806.baitaplon.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payment/momo")
@CrossOrigin(origins = "http://localhost:3000")
public class MomoController {

    @Autowired
    private MomoService momoService;

    @Autowired
    private OrderService orderService;

    /**
     * ✅ 1️⃣ API tạo thanh toán MoMo (React gọi khi user chọn “Thanh toán bằng MoMo”)
     */
    @PostMapping("/create")
    public ResponseEntity<?> createPayment(@RequestBody Map<String, Object> body) {
        try {
            Long orderId = Long.parseLong(body.get("orderId").toString());
            double amount = Double.parseDouble(body.get("amount").toString());

            String payUrl = momoService.createPayment(orderId, amount);

            return ResponseEntity.ok(Map.of(
                    "orderId", orderId,
                    "payUrl", payUrl
            ));
        } catch (Exception e) {
            System.err.println("❌ [MoMo] Tạo thanh toán thất bại: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", e.getMessage(),
                    "message", "Tạo URL thanh toán MoMo thất bại"
            ));
        }
    }

    /**
     * ✅ 2️⃣ API IPN callback từ MoMo (MoMo POST về đây sau khi người dùng thanh toán)
     * Ví dụ payload:
     * {
     *   "orderId": "1760913724653_10",
     *   "resultCode": 0,
     *   "message": "Success"
     * }
     */
    @PostMapping("/ipn")
    public ResponseEntity<?> handleMomoIPN(@RequestBody Map<String, Object> payload) {
        System.out.println("🔔 [MoMo IPN] Payload nhận được: " + payload);

        try {
            // === 1️⃣ Lấy orderId gốc từ MoMo ===
            String momoOrderId = (String) payload.get("orderId");
            if (momoOrderId == null || momoOrderId.isEmpty()) {
                System.err.println("⚠️ momoOrderId bị thiếu hoặc rỗng");
                return ResponseEntity.badRequest().body(Map.of("message", "INVALID_ORDER_ID"));
            }

            // === 2️⃣ Lấy mã kết quả thanh toán ===
            String resultCode = String.valueOf(payload.get("resultCode"));
            String message = String.valueOf(payload.get("message"));
            System.out.println("📦 momoOrderId=" + momoOrderId + " | resultCode=" + resultCode + " | message=" + message);

            // === 3️⃣ Cập nhật trạng thái đơn hàng theo momo_order_id ===
            if ("0".equals(resultCode)) {
                orderService.updateOrderStatusByMomo(momoOrderId, "PAID");
                System.out.println("✅ [MoMo IPN] Đơn hàng MoMo " + momoOrderId + " đã thanh toán thành công.");
            } else {
                orderService.updateOrderStatusByMomo(momoOrderId, "FAILED");
                System.out.println("❌ [MoMo IPN] Thanh toán thất bại hoặc bị hủy cho đơn MoMo " + momoOrderId);
            }

            // === 4️⃣ Phản hồi cho MoMo ===
            return ResponseEntity.ok(Map.of(
                    "message", "IPN_RECEIVED_OK",
                    "momoOrderId", momoOrderId,
                    "status", "0".equals(resultCode) ? "PAID" : "FAILED"
            ));

        } catch (Exception e) {
            System.err.println("❌ [MoMo IPN] Lỗi xử lý IPN: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", e.getMessage(),
                    "message", "SERVER_ERROR"
            ));
        }
    }
}
