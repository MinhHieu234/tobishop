package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.dto.OrderDTO;
import dh12c2.hieu806.baitaplon.entity.Order;
import dh12c2.hieu806.baitaplon.entity.OrderStatus;
import dh12c2.hieu806.baitaplon.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/orders")
@CrossOrigin(origins = "*")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ================== LẤY DANH SÁCH ĐƠN HÀNG ==================
    @GetMapping
    public ResponseEntity<?> getAllOrders() {
        try {
            List<OrderDTO> list = orderService.getAllOrders().stream()
                    .map(OrderDTO::fromEntity)
                    .collect(Collectors.toList());

            if (list.isEmpty()) {
                return ResponseEntity.ok(Map.of("message", "Chưa có đơn hàng nào trong hệ thống"));
            }

            System.out.println("📦 Admin truy cập danh sách đơn hàng, tổng số: " + list.size());
            return ResponseEntity.ok(list);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Lỗi khi lấy danh sách đơn hàng: " + e.getMessage()));
        }
    }

    // ================== CẬP NHẬT TRẠNG THÁI ĐƠN HÀNG ==================
    @PutMapping("/{orderId}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long orderId,
            @RequestParam("status") OrderStatus status
    ) {
        try {
            Order order = orderService.updateStatus(orderId, status);
            System.out.println("✅ Admin đã cập nhật trạng thái đơn #" + orderId + " thành " + status);
            return ResponseEntity.ok(OrderDTO.fromEntity(order));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Không thể cập nhật trạng thái đơn hàng: " + e.getMessage()));
        }
    }

    // ================== LẤY CHI TIẾT MỘT ĐƠN HÀNG ==================
    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderDetail(@PathVariable Long orderId) {
        try {
            Order order = orderService.findById(orderId);
            return ResponseEntity.ok(OrderDTO.fromEntity(order));
        } catch (Exception e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }
}
