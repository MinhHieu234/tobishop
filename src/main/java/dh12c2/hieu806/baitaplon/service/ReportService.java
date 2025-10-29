package dh12c2.hieu806.baitaplon.service;

import dh12c2.hieu806.baitaplon.entity.Order;
import dh12c2.hieu806.baitaplon.entity.OrderItem;
import dh12c2.hieu806.baitaplon.entity.OrderStatus;
import dh12c2.hieu806.baitaplon.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {
    private final OrderRepository orderRepo;

    public ReportService(OrderRepository orderRepo) {
        this.orderRepo = orderRepo;
    }

    // ================== 1. Tổng doanh thu ==================
    public double getTotalRevenue() {
        return orderRepo.findAll().stream()
                .filter(o -> o.getStatus() == OrderStatus.PAID)
                .mapToDouble(Order::getTotalPrice)
                .sum();
    }

    // ================== 2. Doanh thu theo tháng ==================
    public Map<Integer, Double> getRevenueByMonth(int year) {
        return orderRepo.findAll().stream()
                .filter(o -> o.getStatus() == OrderStatus.PAID)
                .filter(o -> o.getCreatedAt().getYear() == year)
                .collect(Collectors.groupingBy(
                        o -> o.getCreatedAt().getMonthValue(),
                        Collectors.summingDouble(Order::getTotalPrice)
                ));
    }

    // ================== 3. Top sản phẩm bán chạy ==================
    public Map<String, Long> getTopProducts(int limit) {
        return orderRepo.findAll().stream()
                .filter(o -> o.getStatus() == OrderStatus.PAID)
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.groupingBy(
                        oi -> oi.getProduct().getName(),
                        Collectors.summingLong(OrderItem::getQuantity)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    // ================== 4. Thống kê đơn hàng theo trạng thái ==================
    public Map<OrderStatus, Long> getOrderCountByStatus() {
        return orderRepo.findAll().stream()
                .collect(Collectors.groupingBy(
                        Order::getStatus,
                        Collectors.counting()
                ));
    }
}
