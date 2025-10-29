package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.repository.OrderRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.*;

@RestController
@RequestMapping("/api/admin/stats")
@CrossOrigin(origins = "*")
public class AdminStatsController {

    private final OrderRepository orderRepo;

    public AdminStatsController(OrderRepository orderRepo) {
        this.orderRepo = orderRepo;
    }

    // 🧾 Thống kê số lượng đơn hàng theo trạng thái
    @GetMapping("/orders")
    public ResponseEntity<?> getOrderStatusStats() {
        try {
            List<Map<String, Object>> stats = orderRepo.countOrdersByStatus();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "❌ Lỗi thống kê đơn hàng: " + e.getMessage()));
        }
    }

    // 💰 Thống kê doanh thu theo tháng
    @GetMapping("/revenue")
    public ResponseEntity<?> getRevenueByMonth() {
        try {
            List<Map<String, Object>> stats = orderRepo.getRevenueByMonth();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "❌ Lỗi thống kê doanh thu: " + e.getMessage()));
        }
    }
}
