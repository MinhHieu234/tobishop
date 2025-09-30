package dh12c2.hieu806.baitaplon.dto;

import dh12c2.hieu806.baitaplon.entity.Order;
import java.util.List;
import java.util.stream.Collectors;

public class OrderDTO {
    private Long id;
    private String status;
    private Double totalPrice;
    private UserDTO user;  // Thêm user
    private List<OrderItemDTO> items;

    public OrderDTO(Long id, String status, Double totalPrice, UserDTO user, List<OrderItemDTO> items) {
        this.id = id;
        this.status = status;
        this.totalPrice = totalPrice;
        this.user = user;
        this.items = items;
    }

    // ===== Getters =====
    public Long getId() { return id; }
    public String getStatus() { return status; }
    public Double getTotalPrice() { return totalPrice; }
    public UserDTO getUser() { return user; }
    public List<OrderItemDTO> getItems() { return items; }

    // ===== Convert Entity -> DTO =====
    public static OrderDTO fromEntity(Order order) {
        return new OrderDTO(
                order.getId(),
                order.getStatus(),
                order.getTotalPrice(),
                UserDTO.fromEntity(order.getUser()),
                order.getItems().stream()
                        .map(OrderItemDTO::fromEntity)
                        .collect(Collectors.toList())
        );
    }
}
