package dh12c2.hieu806.baitaplon.service;

import dh12c2.hieu806.baitaplon.dto.OrderDTO;
import dh12c2.hieu806.baitaplon.dto.OrderItemDTO;
import dh12c2.hieu806.baitaplon.dto.UserDTO;
import dh12c2.hieu806.baitaplon.entity.*;
import dh12c2.hieu806.baitaplon.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private final OrderRepository orderRepo;
    private final OrderItemRepository orderItemRepo;
    private final CartItemRepository cartRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;

    public OrderService(OrderRepository orderRepo,
                        OrderItemRepository orderItemRepo,
                        CartItemRepository cartRepo,
                        ProductRepository productRepo,
                        UserRepository userRepo) {
        this.orderRepo = orderRepo;
        this.orderItemRepo = orderItemRepo;
        this.cartRepo = cartRepo;
        this.productRepo = productRepo;
        this.userRepo = userRepo;
    }

    // ================== GIỎ HÀNG ==================
    public List<CartItem> getCart(Long userId) {
        return cartRepo.findByUserId(userId);
    }

    public CartItem addToCart(Long userId, Long productId, int qty) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Nếu đã có sản phẩm trong giỏ thì update số lượng
        List<CartItem> existingItems = cartRepo.findByUserId(userId);
        for (CartItem ci : existingItems) {
            if (ci.getProduct().getId().equals(productId)) {
                ci.setQuantity(ci.getQuantity() + qty);
                return cartRepo.save(ci);
            }
        }

        // Nếu chưa có thì thêm mới
        CartItem item = new CartItem();
        item.setUser(user);
        item.setProduct(product);
        item.setQuantity(qty);
        return cartRepo.save(item);
    }

    // ================== CHECKOUT ==================
    public Order placeOrder(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<CartItem> cart = cartRepo.findByUserId(userId);

        if (cart.isEmpty()) {
            throw new RuntimeException("Cart is empty, cannot checkout");
        }

        Order order = new Order();
        order.setUser(user);
        order.setStatus("pending");

        double total = 0.0;
        for (CartItem ci : cart) {
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(ci.getProduct());
            oi.setQuantity(ci.getQuantity());
            oi.setPrice(ci.getProduct().getPrice() * ci.getQuantity());

            order.getItems().add(oi);
            total += oi.getPrice();
        }
        order.setTotalPrice(total);

        // Lưu order + items (cascade sẽ tự động lưu nếu entity đã mapping đúng)
        Order savedOrder = orderRepo.save(order);

        // Xóa giỏ hàng sau khi đặt
        cartRepo.deleteAll(cart);

        return savedOrder;
    }

    // ================== ADMIN ==================
    public Order updateStatus(Long orderId, String status) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);
        return orderRepo.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepo.findAll();
    }

    // ================== USER ==================
    public List<Order> getOrdersByUser(Long userId) {
        return orderRepo.findByUserId(userId);
    }

    // ================== DTO LỊCH SỬ & CHI TIẾT ==================
    public List<OrderDTO> getOrderHistoryDTO(Long userId) {
        return getOrdersByUser(userId).stream()
                .map(this::toOrderDTO)
                .collect(Collectors.toList());
    }

    public OrderDTO getOrderDetailDTO(Long orderId, Long userId) {
        Order order = getOrderDetail(orderId, userId);
        return toOrderDTO(order);
    }

    private OrderDTO toOrderDTO(Order order) {
        return new OrderDTO(
                order.getId(),
                order.getStatus(),
                order.getTotalPrice(),
                UserDTO.fromEntity(order.getUser()),   // ✅ thêm user
                order.getItems().stream()
                        .map(OrderItemDTO::fromEntity)
                        .collect(Collectors.toList())
        );
    }

    // ================== HỖ TRỢ ==================
    public Order getOrderDetail(Long orderId, Long userId) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if (!order.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied: This order does not belong to you");
        }
        return order;
    }

    public Order findById(Long orderId) {
        return orderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }
}
