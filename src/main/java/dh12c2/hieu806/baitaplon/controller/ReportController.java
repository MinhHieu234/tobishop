package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.entity.OrderStatus;
import dh12c2.hieu806.baitaplon.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // 1. Tổng doanh thu
    @GetMapping("/revenue")
    public ResponseEntity<?> getTotalRevenue() {
        return ResponseEntity.ok(Map.of("totalRevenue", reportService.getTotalRevenue()));
    }

    // 2. Doanh thu theo tháng
    @GetMapping("/revenue/month/{year}")
    public ResponseEntity<?> getRevenueByMonth(@PathVariable int year) {
        return ResponseEntity.ok(reportService.getRevenueByMonth(year));
    }

    // 3. Top sản phẩm bán chạy
    @GetMapping("/top-products")
    public ResponseEntity<?> getTopProducts(@RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(reportService.getTopProducts(limit));
    }

    // 4. Thống kê đơn hàng theo trạng thái
    @GetMapping("/orders/status")
    public ResponseEntity<?> getOrderCountByStatus() {
        return ResponseEntity.ok(reportService.getOrderCountByStatus());
    }
}
