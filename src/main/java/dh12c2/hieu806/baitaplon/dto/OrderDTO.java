package dh12c2.hieu806.baitaplon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import dh12c2.hieu806.baitaplon.entity.Order;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class OrderDTO {

    private Long id;

    private String status;

    @JsonProperty("totalPrice")
    private Double totalPrice;

    @JsonProperty("createdAt")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Ho_Chi_Minh")
    private LocalDateTime createdAt;

    @JsonProperty("updatedAt")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Ho_Chi_Minh")
    private LocalDateTime updatedAt;

    private UserDTO user; // ✅ người mua (user)
    private List<OrderItemDTO> items;

    // ===== Constructor =====
    public OrderDTO(
            Long id,
            String status,
            Double totalPrice,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            UserDTO user,
            List<OrderItemDTO> items
    ) {
        this.id = id;
        this.status = status;
        this.totalPrice = totalPrice;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.user = user;
        this.items = items;
    }

    // ===== Getters =====
    public Long getId() { return id; }
    public String getStatus() { return status; }
    public Double getTotalPrice() { return totalPrice; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public UserDTO getUser() { return user; }
    public List<OrderItemDTO> getItems() { return items; }

    // ===== Convert Entity -> DTO =====
    public static OrderDTO fromEntity(Order order) {
        return new OrderDTO(
                order.getId(),
                order.getStatus().name(),
                order.getTotalPrice(),
                order.getCreatedAt(),      // ✅ thêm createdAt
                order.getUpdatedAt(),      // ✅ thêm updatedAt
                UserDTO.fromEntity(order.getUser()),
                order.getItems() != null
                        ? order.getItems().stream()
                        .map(OrderItemDTO::fromEntity)
                        .collect(Collectors.toList())
                        : null
        );
    }
}
